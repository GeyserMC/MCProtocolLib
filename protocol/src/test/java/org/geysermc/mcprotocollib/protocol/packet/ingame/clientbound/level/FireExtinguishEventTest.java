package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.UnknownLevelEventData;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class FireExtinguishEventTest {
    @ParameterizedTest
    @ValueSource(ints = {-1, 2})
    void forwardsUnrecognizedExtinguishParameters(int value) {
        ByteBuf input = Unpooled.buffer();
        ByteBuf output = Unpooled.buffer();
        try {
            input.writeInt(1009).writeLong(0).writeInt(value).writeBoolean(false);
            ClientboundLevelEventPacket packet = new ClientboundLevelEventPacket(input.duplicate());
            assertEquals(value, assertInstanceOf(UnknownLevelEventData.class, packet.getData()).getData());
            packet.serialize(output);
            assertEquals(input, output);
        } finally {
            input.release();
            output.release();
        }
    }
}
