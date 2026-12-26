package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.ElectricSparkData;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.LevelEventType;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.UnknownLevelEventData;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelEventPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ElectricSparkTest {
    @Test
    void roundTripAxesAndUnknownValues() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            for (ElectricSparkData data : ElectricSparkData.values()) {
                new ClientboundLevelEventPacket(LevelEventType.PARTICLES_ELECTRIC_SPARK, Vector3i.ZERO, data).serialize(buffer);
                assertEquals(data, new ClientboundLevelEventPacket(buffer).getData());
            }
            UnknownLevelEventData unknown = new UnknownLevelEventData(Integer.MAX_VALUE);
            new ClientboundLevelEventPacket(LevelEventType.PARTICLES_ELECTRIC_SPARK, Vector3i.ZERO, unknown).serialize(buffer);
            assertEquals(unknown.getData(), ((UnknownLevelEventData) new ClientboundLevelEventPacket(buffer).getData()).getData());
        } finally {
            buffer.release();
        }
    }
}
