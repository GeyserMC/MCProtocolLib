package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.EnterCreditsValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.GameEvent;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundGameEventPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EndCreditsTest {
    @Test
    void showCreditsEvenWithZeroParameter() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundGameEventPacket(GameEvent.WIN_GAME, EnterCreditsValue.FIRST_TIME).serialize(buffer);
            assertEquals(0f, buffer.getFloat(buffer.writerIndex() - Float.BYTES));
            assertEquals(EnterCreditsValue.FIRST_TIME, new ClientboundGameEventPacket(buffer).getValue());
        } finally {
            buffer.release();
        }
    }
}
