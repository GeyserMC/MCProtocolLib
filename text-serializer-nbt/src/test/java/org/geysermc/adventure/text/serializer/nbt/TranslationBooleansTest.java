package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslationArgument;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TranslationBooleansTest {
    @Test
    void encodeBooleansAsByteTags() {
        Component text = Component.translatable("example", TranslationArgument.bool(true), TranslationArgument.bool(false));
        NbtMap encoded = (NbtMap) NbtComponentSerializer.nbt().serialize(text);
        assertEquals(List.of((byte) 1, (byte) 0), encoded.getList("with", NbtType.BYTE));
    }
}
