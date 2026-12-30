package org.geysermc.mcprotocollib.protocol.data.game.entity.metadata;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.kyori.adventure.key.Key;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.LodestoneTracker;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class GlobalPosTest {
    @Test
    void comparesIndependentlyDecodedLodestoneTargets() {
        Key dimension = Key.key("minecraft:overworld");
        Vector3i position = Vector3i.from(10, 64, 10);
        GlobalPos target = new GlobalPos(dimension, position);
        ByteBuf buffer = Unpooled.buffer();
        try {
            ItemTypes.writeLodestoneTarget(buffer, new LodestoneTracker(target, true));
            DataComponents first = new DataComponents(new HashMap<>());
            DataComponents second = new DataComponents(new HashMap<>());
            first.put(DataComponentTypes.LODESTONE_TRACKER, ItemTypes.readLodestoneTarget(buffer.duplicate()));
            second.put(DataComponentTypes.LODESTONE_TRACKER, ItemTypes.readLodestoneTarget(buffer.duplicate()));
            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());
            assertNotEquals(target, new GlobalPos(Key.key("minecraft:the_nether"), position));
            assertNotEquals(target, new GlobalPos(dimension, position.add(1, 0, 0)));
        } finally {
            buffer.release();
        }
    }
}
