package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgument;
import org.cloudburstmc.nbt.NbtMap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TranslationArraysTest {
    @Test
    void readPrimitiveArraysWithoutChangingNumberTypes() {
        check(new byte[]{1, 0}, List.of((byte) 1, (byte) 0));
        check(new int[]{2, 3}, List.of(2, 3));
        check(new long[]{Long.MAX_VALUE}, List.of(Long.MAX_VALUE));
    }

    private void check(Object array, List<? extends Number> expected) {
        var tag = NbtMap.builder().putString("translate", "example");
        tag.put("with", array);
        var component = (TranslatableComponent) NbtComponentSerializer.nbt().deserialize(tag.build());
        assertEquals(expected, component.arguments().stream().map(TranslationArgument::value).toList());
    }
}
