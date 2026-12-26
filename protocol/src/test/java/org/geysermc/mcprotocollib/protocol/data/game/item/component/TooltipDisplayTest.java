package org.geysermc.mcprotocollib.protocol.data.game.item.component;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TooltipDisplayTest {
    @Test
    void ignoresDuplicatesAndPreservesFirstOccurrenceOnWrite() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            buffer.writeBoolean(true).writeBoolean(false);
            MinecraftTypes.writeVarInt(buffer, 3);
            for (DataComponentType<?> type : List.of(DataComponentTypes.LORE, DataComponentTypes.CUSTOM_NAME, DataComponentTypes.LORE)) {
                MinecraftTypes.writeVarInt(buffer, type.getId());
            }
            TooltipDisplay display = ItemTypes.readTooltipDisplay(buffer);
            assertEquals(new TooltipDisplay(true, false, Set.of(DataComponentTypes.CUSTOM_NAME, DataComponentTypes.LORE)), display);
            assertThrows(UnsupportedOperationException.class, () -> display.hiddenComponents().clear());
            ItemTypes.writeTooltipDisplay(buffer.clear(), display);
            buffer.skipBytes(2);
            assertEquals(2, MinecraftTypes.readVarInt(buffer));
            assertEquals(DataComponentTypes.LORE.getId(), MinecraftTypes.readVarInt(buffer));
            assertEquals(DataComponentTypes.CUSTOM_NAME.getId(), MinecraftTypes.readVarInt(buffer));
        } finally {
            buffer.release();
        }
    }
}
