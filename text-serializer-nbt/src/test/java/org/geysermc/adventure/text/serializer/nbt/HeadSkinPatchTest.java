package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeadSkinPatchTest {
    @Test
    void preserveSkinFieldsAlongsideAnOrdinaryPropertyOfTheSameName() {
        NbtMap property = NbtMap.builder().putString("name", "cape").putString("value", "ordinary").build();
        NbtMap player = NbtMap.builder().putString("name", "Alex").putString("texture", "minecraft:body")
                .putString("cape", "minecraft:cloak").putString("elytra", "minecraft:wings").putString("model", "slim")
                .putList("properties", NbtType.COMPOUND, property).build();
        NbtMap input = NbtMap.builder().putCompound("player", player).build();
        var serializer = NbtComponentSerializer.nbt();
        ObjectComponent component = (ObjectComponent) serializer.deserialize(input);
        PlayerHeadObjectContents contents = (PlayerHeadObjectContents) component.contents();
        assertEquals(3, contents.profileProperties().stream().filter(NbtSkinPatchProperty.class::isInstance).count());
        assertEquals(input, serializer.serialize(component.contents(contents.toBuilder().build())));
    }
}
