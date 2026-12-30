package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundUpdateAdvancementsPacket;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CriterionDateTest {
    @Test
    void preserveAbsentAndPreEpochDates() {
        Map<String, Long> criteria = new HashMap<>();
        criteria.put("obtained", -1L);
        criteria.put("missing", null);
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundUpdateAdvancementsPacket(false, new Advancement[0], new Key[0],
                    Map.of(Key.key("minecraft:root"), criteria), true).serialize(buffer);
            ClientboundUpdateAdvancementsPacket decoded = new ClientboundUpdateAdvancementsPacket(buffer);
            assertEquals(-1L, decoded.getCriterionDate(Key.key("minecraft:root"), "obtained"));
            assertNull(decoded.getCriterionDate(Key.key("minecraft:root"), "missing"));
            assertTrue(decoded.getProgress(Key.key("minecraft:root")).containsKey("missing"));
        } finally {
            buffer.release();
        }
    }
}
