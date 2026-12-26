package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.GameEvent;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundGameEventPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EndCreditsTest {
    @Test
    void roundTripWinGameWithoutAValue() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundGameEventPacket(GameEvent.WIN_GAME, null).serialize(buffer);
            ClientboundGameEventPacket packet = new ClientboundGameEventPacket(buffer);
            assertEquals(GameEvent.WIN_GAME, packet.getNotification());
            assertNull(packet.getValue());
        } finally {
            buffer.release();
        }
    }
}
