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
        NbtPlayerHead head = NbtPlayerHead.from(contents);
        assertEquals(1, head.profile().profileProperties().size());
        assertEquals("ordinary", head.profile().profileProperties().getFirst().value());
        assertEquals("minecraft:cloak", head.cape().asString());
        assertEquals("minecraft:wings", head.elytra().asString());
        assertEquals(NbtPlayerHead.Model.SLIM, head.model());
        assertEquals(input, serializer.serialize(component.contents(contents.toBuilder().build())));
    }
}
