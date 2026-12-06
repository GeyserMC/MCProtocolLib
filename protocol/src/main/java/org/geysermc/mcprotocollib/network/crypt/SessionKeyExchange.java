package org.geysermc.mcprotocollib.network.crypt;

import io.netty.channel.ChannelId;
import lombok.AllArgsConstructor;

import javax.crypto.KeyAgreement;
import javax.crypto.SecretKey;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.interfaces.XECPublicKey;
import java.security.spec.NamedParameterSpec;

@AllArgsConstructor
public class SessionKeyExchange {
    private static final byte[] SALT = ByteBuffer.allocate(24)
        .putLong(3195254534265565831L)
        .putLong(8302438179253405948L)
        .putLong(6794457759077931664L)
        .array();

    private final SessionCommonInfo commonInfo;
    private final String ownName;
    private final boolean server;
    private final KeyPair ownKeyPair;

    public static KeyPair createKeyPair(SecureRandom random) {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("XDH");
            keyPairGenerator.initialize(NamedParameterSpec.X25519, random);
            return keyPairGenerator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException(e);
        }
    }

    public SessionCommonInfo commonInfo() {
        return this.commonInfo;
    }

    public PublicKey publicKey() {
        return this.ownKeyPair.getPublic();
    }

    public SessionKeys createSessionKeys(PublicPeerInfo peerInfo) {
        PublicPeerInfo ownInfo = new PublicPeerInfo(this.ownKeyPair.getPublic(), this.ownName);
        // Java 22+ has AsymmetricKey#getParams, with which the instanceof check is unnecessary
        if (peerInfo.publicKey() instanceof XECPublicKey xecKey && xecKey.getParams() instanceof NamedParameterSpec namedParameterSpec && namedParameterSpec.getName().equals(NamedParameterSpec.X25519.getName())) {
            PublicPeerInfo peerAInfo = this.server ? ownInfo : peerInfo;
            PublicPeerInfo peerBInfo = this.server ? peerInfo : ownInfo;
            String connectionParams = "a=" + peerAInfo.name() + ";b=" + peerBInfo.name() + ";protocol=" + this.commonInfo.protocolVersion();
            String authParams = "a=" + peerAInfo.name() + ";b=" + peerBInfo.name();

            try {
                KeyAgreement keyAgreement = KeyAgreement.getInstance("XDH");
                keyAgreement.init(this.ownKeyPair.getPrivate(), NamedParameterSpec.X25519);
                keyAgreement.doPhase(peerInfo.publicKey(), true);
                byte[] sharedSecret = keyAgreement.generateSecret();
                HKDF hkdf = new HKDF(sharedSecret, ByteBuffer.allocate(32).putLong(commonInfo.salt()).put(SALT).array());
                SecretKey aToB = hkdf.deriveKey("AES", ("a_to_b;" + connectionParams).getBytes(StandardCharsets.UTF_8), 16);
                SecretKey bToA = hkdf.deriveKey("AES", ("b_to_a;" + connectionParams).getBytes(StandardCharsets.UTF_8), 16);
                SecretKey authSignatureKey = hkdf.deriveKey("HmacSHA256", ("authenticate;" + authParams).getBytes(StandardCharsets.UTF_8), 32);
                SecretKey integritySignatureKey = hkdf.deriveKey("HmacSHA256", ("verify;" + authParams).getBytes(StandardCharsets.UTF_8), 32);
                return new SessionKeys(this.commonInfo, peerAInfo, peerBInfo, aToB, bToA, authSignatureKey, integritySignatureKey);
            } catch (GeneralSecurityException e) {
                throw new IllegalStateException("Failed to generated session keys.", e);
            }
        } else {
            throw new IllegalArgumentException("Wrong curve parameters");
        }
    }

    public static SessionKeyExchange createClientSide(String clientName, int protocolVersion, long salt, boolean authRequested) {
        SessionCommonInfo info = new SessionCommonInfo(protocolVersion, salt, authRequested);
        SecureRandom random = new SecureRandom();
        return new SessionKeyExchange(info, clientName, false, createKeyPair(random));
    }

    public static class ServerSideFactory {
        private final SecureRandom secureRandom;
        private long randomSeed;
        private KeyPair keyPair;
        private long lastRekeyTimeMs;
        private final long minRekeyTimeMs;

        public ServerSideFactory(SecureRandom secureRandom, long minRekeyTimeMs) {
            this.secureRandom = secureRandom;
            this.minRekeyTimeMs = minRekeyTimeMs;
            this.rekey();
        }

        private void rekey() {
            this.randomSeed = (this.secureRandom.nextLong() ^ 25214903917L) & 281474976710655L;
            this.keyPair = SessionKeyExchange.createKeyPair(this.secureRandom);
            this.lastRekeyTimeMs = System.nanoTime() / 1000000L;
        }

        private void rekeyIfNeeded() {
            if (this.minRekeyTimeMs == 0L) {
                this.rekey();
            } else {
                long currentTime = System.nanoTime() / 1000000L;
                if (currentTime - this.lastRekeyTimeMs > this.minRekeyTimeMs) {
                    this.rekey();
                }
            }
        }

        public SessionKeyExchange createServerSide(ChannelId channelId, String serverName, int protocolVersion, boolean authRequested) {
            this.rekeyIfNeeded();
            long salt = this.nextNonce(channelId);
            SessionCommonInfo info = new SessionCommonInfo(protocolVersion, salt, authRequested);
            return this.createExchange(info, serverName);
        }

        private SessionKeyExchange createExchange(SessionCommonInfo sessionCommonInfo, String serverName) {
            return new SessionKeyExchange(sessionCommonInfo, serverName, true, this.keyPair);
        }

        private long nextNonce(ChannelId channelId) {
            return (((long)this.next() << 32) + this.next()) + channelId.hashCode();
        }

        private int next() {
            long newSeed = this.randomSeed * 25214903917L + 11L & 281474976710655L;
            this.randomSeed = newSeed;
            return (int)(newSeed >> 48 - 32);
        }
    }
}
