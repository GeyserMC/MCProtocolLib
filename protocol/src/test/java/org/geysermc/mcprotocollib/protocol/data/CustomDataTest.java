package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemTypes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomDataTest {
    @Test
    void readCompoundAndFlattenedCustomData() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            NbtMap expected = NbtMap.builder().putInt("value", 42).build();
            MinecraftTypes.writeAnyTag(buffer, expected);
            MinecraftTypes.writeAnyTag(buffer, "{value:42}");
            MinecraftTypes.writeAnyTag(buffer, "[1,2]");

            assertEquals(expected, ItemTypes.readCustomData(buffer));
            assertEquals(expected, ItemTypes.readCustomData(buffer));
            assertThrows(IllegalArgumentException.class, () -> ItemTypes.readCustomData(buffer));
        } finally {
            buffer.release();
        }
    }
}
