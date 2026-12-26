package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HeadPropertyMapTest {
    @Test
    void retainEveryValueUnderThePropertyName() {
        NbtMap properties = NbtMap.builder().putList("textures", NbtType.STRING, "first", "second").build();
        var profile = ResolvableProfileSerializerImpl.deserialize(NbtMap.builder().putCompound("properties", properties).build()).build();
        assertEquals(List.of(PlayerHeadObjectContents.property("textures", "first"),
                PlayerHeadObjectContents.property("textures", "second")), profile.profileProperties());
        var encoded = ResolvableProfileSerializerImpl.serialize(profile);
        assertEquals(profile, ResolvableProfileSerializerImpl.deserialize(encoded).build());
    }
}
