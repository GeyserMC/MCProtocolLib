package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelEventPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnknownLevelEventDataTest {
    @Test
    void comparesRawPayloadsOnKnownEvents() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            LevelEventType event = LevelEventType.PARTICLES_TRIAL_SPAWNER_SPAWN;
            var packet = new ClientboundLevelEventPacket(event, Vector3i.ZERO, new UnknownLevelEventData(1));
            packet.serialize(buffer);
            var decoded = new ClientboundLevelEventPacket(buffer);
            assertEquals(packet, decoded);
            assertEquals(packet.hashCode(), decoded.hashCode());
            assertNotEquals(packet, decoded.withData(new UnknownLevelEventData(0)));
        } finally {
            buffer.release();
        }
    }
}
