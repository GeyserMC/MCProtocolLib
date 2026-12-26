package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.jspecify.annotations.Nullable;

/**
 * A player skin field that Adventure cannot represent directly. The NBT serializer
 * writes these entries on the player object, outside its profile properties.
 * Consumers should distinguish them by type, since a regular property can have the same name.
 */
public record NbtSkinPatchProperty(String name, String value) implements PlayerHeadObjectContents.ProfileProperty {
    public NbtSkinPatchProperty {
        if (!name.equals("cape") && !name.equals("elytra") && !name.equals("model")) {
            throw new IllegalArgumentException("Unknown skin patch field: " + name);
        }
    }

    @Override
    public @Nullable String signature() {
        return null;
    }
}
