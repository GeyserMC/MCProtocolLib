package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundPlayerActionPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionValueTest {
    @Test
    void playerActionReadsTheFaceAsAnUnsignedByte() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            buffer.writeByte(0).writeLong(0).writeByte(255).writeByte(7);
            ServerboundPlayerActionPacket packet = new ServerboundPlayerActionPacket(buffer);
            assertEquals(Direction.SOUTH, packet.getFace());
            assertEquals(7, packet.getSequence());
        } finally {
            buffer.release();
        }
    }
}
