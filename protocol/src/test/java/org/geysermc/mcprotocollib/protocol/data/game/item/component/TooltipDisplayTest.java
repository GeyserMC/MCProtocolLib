package org.geysermc.mcprotocollib.protocol.data.game.item.component;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TooltipDisplayTest {
    @Test
    void comparesHiddenComponentsAsASetAndPreservesOrder() {
        var order = List.of(DataComponentTypes.LORE, DataComponentTypes.CUSTOM_NAME);
        var display = new TooltipDisplay(true, false, new LinkedHashSet<>(order));
        ByteBuf buffer = Unpooled.buffer();
        try {
            ItemTypes.writeTooltipDisplay(buffer, display);
            TooltipDisplay decoded = ItemTypes.readTooltipDisplay(buffer);
            assertEquals(new TooltipDisplay(true, false, new LinkedHashSet<>(order.reversed())), decoded);
            assertEquals(order, List.copyOf(decoded.hiddenComponents()));
            assertThrows(UnsupportedOperationException.class, () -> decoded.hiddenComponents().clear());
        } finally {
            buffer.release();
        }
    }
}
