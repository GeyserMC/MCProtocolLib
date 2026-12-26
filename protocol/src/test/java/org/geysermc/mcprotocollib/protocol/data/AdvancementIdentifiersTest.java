package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundUpdateAdvancementsPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdvancementIdentifiersTest {
    @Test
    void normalizeAdvancementIdsButKeepCriterionNames() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            buffer.writeBoolean(false);
            MinecraftTypes.writeVarInt(buffer, 0); // added
            MinecraftTypes.writeVarInt(buffer, 1); // removed
            MinecraftTypes.writeString(buffer, "story/root");
            MinecraftTypes.writeVarInt(buffer, 1); // progress
            MinecraftTypes.writeString(buffer, "story/root");
            MinecraftTypes.writeVarInt(buffer, 1);
            MinecraftTypes.writeString(buffer, "My Criterion");
            buffer.writeBoolean(true).writeLong(42L).writeBoolean(true);

            ClientboundUpdateAdvancementsPacket packet = new ClientboundUpdateAdvancementsPacket(buffer);
            Key root = Key.key("minecraft:story/root");
            assertEquals(root, packet.getRemovedAdvancements()[0]);
            assertEquals(42L, packet.getProgress(root).get("My Criterion"));
            packet.serialize(buffer.clear());
            buffer.skipBytes(3);
            assertEquals("minecraft:story/root", MinecraftTypes.readString(buffer));
        } finally {
            buffer.release();
        }
    }
}
