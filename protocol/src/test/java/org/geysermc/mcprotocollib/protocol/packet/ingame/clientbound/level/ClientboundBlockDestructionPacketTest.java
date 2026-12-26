package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.BlockBreakStage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientboundBlockDestructionPacketTest {
    @Test
    void preservesProgressEvenWhenTheAnimationResets() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            for (int progress = 0; progress <= 255; progress++) {
                new ClientboundBlockDestructionPacket(1, Vector3i.ZERO, progress).serialize(buffer.clear());
                ClientboundBlockDestructionPacket decoded = new ClientboundBlockDestructionPacket(buffer);
                assertEquals(progress, decoded.getProgress());
                assertEquals(progress < BlockBreakStage.STAGES.length ? BlockBreakStage.STAGES[progress] : BlockBreakStage.RESET,
                        decoded.getStage());
                decoded.withStage(decoded.getStage()).serialize(buffer.clear());
                assertEquals(progress, buffer.getUnsignedByte(buffer.writerIndex() - 1));
            }
        } finally {
            buffer.release();
        }
    }
}
