package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundSectionBlocksUpdatePacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmptySectionUpdateTest {
    @Test
    void allowCopyingAnEmptyUpdate() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundSectionBlocksUpdatePacket(1, 2, 3).serialize(buffer);
            ClientboundSectionBlocksUpdatePacket copy = new ClientboundSectionBlocksUpdatePacket(buffer).withChunkX(4);
            assertEquals(4, copy.getChunkX());
            assertEquals(0, copy.getEntries().length);
        } finally {
            buffer.release();
        }
    }
}
