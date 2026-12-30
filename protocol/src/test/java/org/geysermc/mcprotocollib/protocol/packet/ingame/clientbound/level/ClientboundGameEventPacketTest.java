package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.GameEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientboundGameEventPacketTest {
    @Test
    void forwardUnknownDemoHintsWithoutOpeningTheWelcomeScreen() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            for (float hint : new float[]{101.5f, 105f}) {
                buffer.clear().writeByte(GameEvent.DEMO_EVENT.ordinal()).writeFloat(hint);
                ClientboundGameEventPacket packet = new ClientboundGameEventPacket(buffer);
                packet.serialize(buffer.clear());
                assertEquals(GameEvent.DEMO_EVENT.ordinal(), buffer.readUnsignedByte());
                assertEquals(hint, buffer.readFloat());
            }
        } finally {
            buffer.release();
        }
    }
}
