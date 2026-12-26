package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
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
            new ClientboundUpdateAdvancementsPacket(false, new Advancement[0], new String[0],
                    Map.of("minecraft:root", criteria), true).serialize(buffer);
            ClientboundUpdateAdvancementsPacket decoded = new ClientboundUpdateAdvancementsPacket(buffer);
            assertEquals(-1L, decoded.getCriterionDate("minecraft:root", "obtained"));
            assertNull(decoded.getCriterionDate("minecraft:root", "missing"));
            assertTrue(decoded.getProgress("minecraft:root").containsKey("missing"));
        } finally {
            buffer.release();
        }
    }
}
