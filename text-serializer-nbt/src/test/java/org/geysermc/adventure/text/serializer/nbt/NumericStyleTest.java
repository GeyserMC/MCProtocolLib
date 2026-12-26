package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.text.format.TextDecoration;
import org.cloudburstmc.nbt.NbtMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumericStyleTest {
    @Test
    void distinguishNumericFlagsFromMissingFlags() {
        var component = NbtComponentSerializer.nbt().deserialize(NbtMap.builder()
                .putString("text", "example").putInt("bold", 1).putLong("italic", 0)
                .putDouble("underlined", -0.5).build());
        assertEquals(TextDecoration.State.TRUE, component.decoration(TextDecoration.BOLD));
        assertEquals(TextDecoration.State.FALSE, component.decoration(TextDecoration.ITALIC));
        assertEquals(TextDecoration.State.TRUE, component.decoration(TextDecoration.UNDERLINED));
        assertEquals(TextDecoration.State.NOT_SET, component.decoration(TextDecoration.OBFUSCATED));
    }
}
