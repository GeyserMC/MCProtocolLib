package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UnknownLevelEventTest {
    @Test
    void recognizesTheSameUnknownIdAcrossReads() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            buffer.writeInt(90000).writeInt(90000).writeInt(90001);
            LevelEvent first = MinecraftTypes.readLevelEvent(buffer);
            assertInstanceOf(UnknownLevelEvent.class, first);
            assertEquals(90000, first.getId());
            Set<LevelEvent> events = Set.of(first);
            assertTrue(events.contains(MinecraftTypes.readLevelEvent(buffer)));
            assertFalse(events.contains(MinecraftTypes.readLevelEvent(buffer)));
        } finally {
            buffer.release();
        }
    }
}
