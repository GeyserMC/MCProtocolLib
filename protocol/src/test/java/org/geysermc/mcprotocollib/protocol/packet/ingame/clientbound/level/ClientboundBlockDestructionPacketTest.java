package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientboundBlockDestructionPacketTest {
    @Test
    void preservesProgressEvenWhenTheAnimationResets() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            MinecraftTypes.writeVarInt(buffer, 1);
            buffer.writeLong(0);
            buffer.writeByte(10);
            ClientboundBlockDestructionPacket packet = new ClientboundBlockDestructionPacket(buffer);
            assertEquals(10, packet.getProgress());

            packet.serialize(buffer.clear());
            MinecraftTypes.readVarInt(buffer);
            buffer.readLong();
            assertEquals(10, buffer.readUnsignedByte());
        } finally {
            buffer.release();
        }
    }
}
