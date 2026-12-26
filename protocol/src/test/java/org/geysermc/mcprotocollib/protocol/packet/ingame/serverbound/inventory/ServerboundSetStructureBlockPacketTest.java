package org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.UpdateStructureBlockAction;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.UpdateStructureBlockMode;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.StructureMirror;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.StructureRotation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServerboundSetStructureBlockPacketTest {
    @Test
    void clampsSignedCoordinatesAndIntegrityOnRead() {
        var packet = new ServerboundSetStructureBlockPacket(Vector3i.ZERO, UpdateStructureBlockAction.values()[0],
                UpdateStructureBlockMode.values()[0], "test", Vector3i.from(-60, 2, 50), Vector3i.from(-1, 4, 64),
                StructureMirror.values()[0], StructureRotation.values()[0], "", 1.5F, 0L, false, false, false, false);
        ByteBuf buffer = Unpooled.buffer();
        try {
            packet.serialize(buffer);
            var decoded = new ServerboundSetStructureBlockPacket(buffer);
            assertEquals(Vector3i.from(-48, 2, 48), decoded.getOffset());
            assertEquals(Vector3i.from(0, 4, 48), decoded.getSize());
            assertEquals(1.0F, decoded.getIntegrity());
            packet.withIntegrity(-0.5F).serialize(buffer.clear());
            assertEquals(0.0F, new ServerboundSetStructureBlockPacket(buffer).getIntegrity());
        } finally {
            buffer.release();
        }
    }
}
