package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClientboundSetDisplayObjectivePacketTest {
    @Test
    void clearsTheSidebarWithAnEmptyWireName() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, null).serialize(buffer);
            ClientboundSetDisplayObjectivePacket packet = new ClientboundSetDisplayObjectivePacket(buffer);
            assertEquals("", packet.getName());
            assertNull(packet.getObjectiveName());
            assertEquals("kills", packet.withName("kills").getObjectiveName());
        } finally {
            buffer.release();
        }
    }
}
