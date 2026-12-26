package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundTransferPacket;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransferPropertiesTest {
    @Test
    void roundTripTransferProperties() {
        for (Map<String, String> properties : List.of(Map.<String, String>of(), Map.of("key", "a & b", "flag", ""))) {
            ClientboundTransferPacket packet = new ClientboundTransferPacket("example.com", 25565, properties);
            ByteBuf buffer = Unpooled.buffer();
            try {
                packet.serialize(buffer);
                assertEquals(packet, new ClientboundTransferPacket(buffer));
                assertFalse(buffer.isReadable());
            } finally {
                buffer.release();
            }
        }
    }
}
