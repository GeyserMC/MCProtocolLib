package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.StorageNBTComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.cloudburstmc.nbt.NbtMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExplicitComponentTypeTest {
    @Test
    void honorExplicitTypesBeforeTryingOtherFields() {
        var serializer = NbtComponentSerializer.nbt();
        assertInstanceOf(TranslatableComponent.class, serializer.deserialize(NbtMap.builder()
                .putString("type", "translatable").putString("text", "ignored").putString("translate", "key").build()));
        assertInstanceOf(StorageNBTComponent.class, serializer.deserialize(NbtMap.builder()
                .putString("nbt", "path").putString("source", "storage").putString("entity", "@s")
                .putString("storage", "minecraft:test").build()));
        var player = (ObjectComponent) serializer.deserialize(NbtMap.builder()
                .putString("object", "player").putString("player", "Alex").putString("sprite", "minecraft:test").build());
        assertInstanceOf(PlayerHeadObjectContents.class, player.contents());
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize(NbtMap.builder()
                .putString("type", "score").putString("text", "ignored").build()));
    }
}
