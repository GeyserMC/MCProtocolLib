package org.geysermc.adventure.text.serializer.nbt;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A player head with skin overrides separated from ordinary profile properties. */
public record NbtPlayerHead(PlayerHeadObjectContents profile, @Nullable Key cape, @Nullable Key elytra, @Nullable Model model) {
    public enum Model {
        WIDE, SLIM
    }

    public static NbtPlayerHead from(PlayerHeadObjectContents contents) {
        Key cape = null;
        Key elytra = null;
        Model model = null;
        List<PlayerHeadObjectContents.ProfileProperty> properties = new ArrayList<>();
        for (var property : contents.profileProperties()) {
            if (property instanceof PatchField field) {
                switch (field.name()) {
                    case "cape" -> cape = Key.key(field.value());
                    case "elytra" -> elytra = Key.key(field.value());
                    case "model" -> model = Model.valueOf(field.value().toUpperCase(Locale.ROOT));
                }
            } else {
                properties.add(property);
            }
        }
        if (properties.size() != contents.profileProperties().size()) {
            contents = ObjectContents.playerHead().name(contents.name()).id(contents.id()).texture(contents.texture())
                    .hat(contents.hat()).profileProperties(properties).build();
        }
        return new NbtPlayerHead(contents, cape, elytra, model);
    }

    public PlayerHeadObjectContents asContents() {
        if (cape == null && elytra == null && model == null) {
            return profile;
        }
        var builder = profile.toBuilder();
        if (cape != null) {
            builder.profileProperty(new PatchField("cape", cape.asString()));
        }
        if (elytra != null) {
            builder.profileProperty(new PatchField("elytra", elytra.asString()));
        }
        if (model != null) {
            builder.profileProperty(new PatchField("model", model.name().toLowerCase(Locale.ROOT)));
        }
        return builder.build();
    }

    // Adventure seals the contents and builder types. These fields survive toBuilder() copies.
    private record PatchField(String name, String value) implements PlayerHeadObjectContents.ProfileProperty {
        @Override
        public @Nullable String signature() {
            return null;
        }
    }
}
