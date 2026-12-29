package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.BreakPotionEventData;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class PotionSplashEventTest {
    @ParameterizedTest
    @ValueSource(ints = {2002, 2007})
    void preservesTheSplashColor(int eventId) {
        ByteBuf input = Unpooled.buffer();
        ByteBuf output = Unpooled.buffer();
        try {
            input.writeInt(eventId).writeLong(0).writeInt(0xFF3366CC).writeBoolean(false);
            ClientboundLevelEventPacket packet = new ClientboundLevelEventPacket(input.duplicate());
            assertEquals(0xFF3366CC, assertInstanceOf(BreakPotionEventData.class, packet.getData()).getColor());
            packet.serialize(output);
            assertEquals(input, output);
        } finally {
            input.release();
            output.release();
        }
    }
}
