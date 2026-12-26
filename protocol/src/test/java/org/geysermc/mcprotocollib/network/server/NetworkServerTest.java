package org.geysermc.mcprotocollib.network.server;

import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class NetworkServerTest {
    @Test
    @Timeout(30)
    void exposesTheAssignedPortAfterBinding() {
        InetSocketAddress requested = new InetSocketAddress("127.0.0.1", 0);
        NetworkServer server = new NetworkServer(requested, MinecraftProtocol::new);
        assertEquals(requested, server.getBindAddress());
        AtomicReference<SocketAddress> callbackAddress = new AtomicReference<>();
        try {
            server.bind(true, () -> callbackAddress.set(server.getBindAddress()));
            assertTrue(server.isListening());
            InetSocketAddress bound = assertInstanceOf(InetSocketAddress.class, server.getBindAddress());
            assertTrue(bound.getPort() > 0);
            assertEquals(requested.getAddress(), bound.getAddress());
            assertEquals(bound, callbackAddress.get());
        } finally {
            server.close(true);
        }
        assertEquals(requested, server.getBindAddress());
    }
}
