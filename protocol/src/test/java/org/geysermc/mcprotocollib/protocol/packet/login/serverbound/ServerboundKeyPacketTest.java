package org.geysermc.mcprotocollib.protocol.packet.login.serverbound;

import org.geysermc.mcprotocollib.protocol.packet.PacketTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.NamedParameterSpec;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ServerboundKeyPacketTest extends PacketTest {
    private KeyPair keyPair;
    private ServerboundKeyPacket packet;
    private byte[] signature;

    @BeforeEach
    public void setup() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("XDH");
            keyPairGenerator.initialize(NamedParameterSpec.X25519, new SecureRandom());
            this.keyPair = keyPairGenerator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to generate test keys.", e);
        }

        this.signature = new byte[32];
        new Random().nextBytes(this.signature);

        this.packet = new ServerboundKeyPacket(this.keyPair.getPublic(), this.signature);
        this.setPackets(this.packet);
    }
}
