package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundUpdateAdvancementsPacket;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AdvancementIdentifiersTest {
    @Test
    void normalizeAdvancementIdsButKeepCriterionNames() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundUpdateAdvancementsPacket(false, new Advancement[0], new String[]{"story/root"},
                    Map.of("story/root", Map.of("criterion", 42L)), true).serialize(buffer);
            ClientboundUpdateAdvancementsPacket packet = new ClientboundUpdateAdvancementsPacket(buffer);
            assertEquals("minecraft:story/root", packet.getRemovedAdvancements()[0]);
            assertEquals(42L, packet.getAchievedDate("minecraft:story/root", "criterion"));
        } finally {
            buffer.release();
        }
    }
}
