package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.level.map.MapIcon;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundMapItemDataPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapDecorationsTest {
    @Test
    void distinguishClearFromNoUpdate() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundMapItemDataPacket(1, (byte) 0, false, null).serialize(buffer);
            new ClientboundMapItemDataPacket(1, (byte) 0, false, new MapIcon[0]).serialize(buffer);
            ClientboundMapItemDataPacket unchanged = new ClientboundMapItemDataPacket(buffer);
            ClientboundMapItemDataPacket clear = new ClientboundMapItemDataPacket(buffer);
            assertFalse(unchanged.hasIconUpdate());
            assertTrue(clear.hasIconUpdate());
            assertArrayEquals(unchanged.getIcons(), clear.getIcons());
            assertNotEquals(unchanged, clear);
        } finally {
            buffer.release();
        }
    }
}
