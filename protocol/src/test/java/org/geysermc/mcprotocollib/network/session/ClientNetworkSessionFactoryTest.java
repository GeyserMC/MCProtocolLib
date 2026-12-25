package org.geysermc.mcprotocollib.network.session;

import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ClientNetworkSessionFactoryTest {
    private final ClientNetworkSessionFactory factory = ClientNetworkSessionFactory.factory()
        .setProtocol(new MinecraftProtocol())
        .setPacketHandlerExecutor(Runnable::run);

    @Test
    public void bindAddressKeepsRemoteAddress() {
        ClientNetworkSession session = factory
            .setAddress("example.invalid", 25565)
            .setBindAddress("127.0.0.1")
            .create();

        assertEquals(InetSocketAddress.createUnresolved("example.invalid", 25565), session.getRemoteAddress());
        assertEquals(new InetSocketAddress("127.0.0.1", 0), session.bindAddress);
    }

    @Test
    public void remoteAddressKeepsBindAddress() {
        ClientNetworkSession session = factory
            .setBindAddress("127.0.0.1", 25566)
            .setAddress("example.invalid")
            .create();

        assertEquals(new InetSocketAddress("127.0.0.1", 25566), session.bindAddress);
    }
}
