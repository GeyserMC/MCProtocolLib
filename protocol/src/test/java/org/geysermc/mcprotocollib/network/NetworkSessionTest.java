package org.geysermc.mcprotocollib.network;

import io.netty.channel.embedded.EmbeddedChannel;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.session.ClientNetworkSession;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class NetworkSessionTest {
    @Test
    void disconnectBeforeActivationClosesLateChannel() {
        ClientNetworkSession session = ClientNetworkSessionFactory.factory()
                .setAddress("localhost")
                .setProtocol(new MinecraftProtocol())
                .setPacketHandlerExecutor(Runnable::run)
                .create();
        List<DisconnectedEvent> events = new ArrayList<>();
        session.addListener(new SessionAdapter() {
            @Override
            public void disconnected(DisconnectedEvent event) {
                events.add(event);
            }
        });

        session.disconnect("Cancelled");
        EmbeddedChannel channel = new EmbeddedChannel(session);
        try {
            assertFalse(channel.isOpen());
            assertFalse(session.isConnected());
            assertEquals(1, events.size());
        } finally {
            channel.finishAndReleaseAll();
        }
    }
}
