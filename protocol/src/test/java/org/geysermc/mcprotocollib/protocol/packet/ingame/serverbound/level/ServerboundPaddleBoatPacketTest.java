package org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServerboundPaddleBoatPacketTest {
    @Test
    void leftPaddleComesFirst() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            buffer.writeBoolean(true).writeBoolean(false);
            ServerboundPaddleBoatPacket packet = new ServerboundPaddleBoatPacket(buffer);
            assertTrue(packet.isLeftPaddleTurning());
            assertFalse(packet.isRightPaddleTurning());
            packet.withLeftPaddleTurning(false).withRightPaddleTurning(true).serialize(buffer.clear());
            assertFalse(buffer.readBoolean());
            assertTrue(buffer.readBoolean());
        } finally {
            buffer.release();
        }
    }
}
