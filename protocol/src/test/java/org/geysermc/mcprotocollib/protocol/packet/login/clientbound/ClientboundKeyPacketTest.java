package org.geysermc.mcprotocollib.protocol.packet.login.clientbound;

import org.geysermc.mcprotocollib.protocol.packet.PacketTest;
import org.junit.jupiter.api.BeforeEach;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.spec.NamedParameterSpec;
import java.util.Random;

public class ClientboundKeyPacketTest extends PacketTest {
    @BeforeEach
    public void setup() {
        KeyPair keyPair;
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("XDH");
            keyPairGenerator.initialize(NamedParameterSpec.X25519, new SecureRandom());
            keyPair = keyPairGenerator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to generate test key pair.", e);
        }

        this.setPackets(new ClientboundKeyPacket(new Random().nextLong(), "server", keyPair.getPublic(), true));
    }
}
