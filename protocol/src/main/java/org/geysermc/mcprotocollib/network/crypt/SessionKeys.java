package org.geysermc.mcprotocollib.network.crypt;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import java.security.GeneralSecurityException;
import java.util.Arrays;

public record SessionKeys(SessionCommonInfo sessionCommonInfo, PublicPeerInfo peerInfoA, PublicPeerInfo peerInfoB, SecretKey streamAToB, SecretKey streamBToA, SecretKey authSignature, SecretKey integritySignature) {
    public String computeKeysAuthenticationDigest() {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(this.authSignature);
            mac.update(this.peerInfoA.publicKey().getEncoded());
            mac.update((byte)'+');
            mac.update(this.peerInfoB.publicKey().getEncoded());
            byte[] authDigest = mac.doFinal();
            return Base32.encode(Arrays.copyOf(authDigest, 25));
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    public byte[] computeIntegrityDigest() {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(this.integritySignature);
            this.sessionCommonInfo.addToDigest(mac);
            mac.update((byte)'+');
            this.peerInfoA.addToDigest(mac);
            mac.update((byte)'+');
            this.peerInfoB.addToDigest(mac);
            return mac.doFinal();
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException(e);
        }
    }

    static class Base32 {
        private static final char[] ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUV".toCharArray();

        static String encode(byte[] data) {
            StringBuilder sb = new StringBuilder((data.length + 4) / 5 * 8);
            int buffer = 0;
            int bits = 0;
            for (byte b : data) {
                buffer = (buffer << 8) | (b & 0xFF);
                bits += 8;
                while (bits >= 5) {
                    sb.append(ALPHABET[(buffer >> (bits - 5)) & 0x1F]);
                    bits -= 5;
                }
                buffer &= (1 << bits) - 1;
            }
            if (bits > 0) {
                sb.append(ALPHABET[(buffer << (5 - bits)) & 0x1F]);
            }
            while (sb.length() % 8 != 0) {
                sb.append('=');
            }
            return sb.toString();
        }
    }
}
