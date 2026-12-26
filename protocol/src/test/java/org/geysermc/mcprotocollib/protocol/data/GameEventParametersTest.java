package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.GameEvent;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.GameEventValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.LimitedCraftingValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.RespawnScreenValue;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundGameEventPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameEventParametersTest {
    @Test
    void applyEachEventsParameterRule() {
        assertEquals(GameMode.CREATIVE, decode(GameEvent.CHANGE_GAME_MODE, 0.75f));
        assertEquals(RespawnScreenValue.IMMEDIATE_RESPAWN, decode(GameEvent.IMMEDIATE_RESPAWN, 0.75f));
        assertEquals(LimitedCraftingValue.UNLIMITED_CRAFTING, decode(GameEvent.LIMITED_CRAFTING, 1.5f));
        assertNull(decode(GameEvent.DEMO_EVENT, 0.75f));
    }

    private GameEventValue decode(GameEvent event, float value) {
        ByteBuf buffer = Unpooled.buffer();
        try {
            buffer.writeByte(event.ordinal()).writeFloat(value);
            return new ClientboundGameEventPacket(buffer).getValue();
        } finally {
            buffer.release();
        }
    }
}
