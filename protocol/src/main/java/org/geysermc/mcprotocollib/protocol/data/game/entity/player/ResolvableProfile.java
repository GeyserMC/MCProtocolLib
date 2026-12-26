package org.geysermc.mcprotocollib.protocol.data.game.entity.player;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.TextureModel;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@EqualsAndHashCode
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public abstract sealed class ResolvableProfile {
    private final GameProfile profile;
    private final @Nullable Key body;
    private final @Nullable Key cape;
    private final @Nullable Key elytra;
    private final @Nullable TextureModel model;
    private final boolean partial;

    public static ResolvableProfile of(GameProfile profile) {
        return of(profile, null, null, null, null, !profile.isComplete());
    }

    public static ResolvableProfile of(GameProfile profile, @Nullable Key body, @Nullable Key cape,
                                       @Nullable Key elytra, @Nullable TextureModel model, boolean partial) {
        if (partial && profile.getProperties().isEmpty() && (profile.getName() != null ^ profile.getId() != null)) {
            return new Dynamic(profile, body, cape, elytra, model);
        }
        if (!partial && (profile.getId() == null || profile.getName() == null)) {
            throw new IllegalArgumentException("A full profile needs both a name and a UUID");
        }
        return new Static(profile, body, cape, elytra, model, partial);
    }

    /** A lookup by name or UUID. Resolved properties are not part of the lookup key. */
    public static final class Dynamic extends ResolvableProfile {
        private Dynamic(GameProfile profile, @Nullable Key body, @Nullable Key cape, @Nullable Key elytra, @Nullable TextureModel model) {
            super(profile, body, cape, elytra, model, true);
        }
    }

    /** A static profile can also arrive in the partial wire format. */
    @EqualsAndHashCode(callSuper = true)
    public static final class Static extends ResolvableProfile {
        private Static(GameProfile profile, @Nullable Key body, @Nullable Key cape, @Nullable Key elytra,
                       @Nullable TextureModel model, boolean partial) {
            super(profile, body, cape, elytra, model, partial);
        }

        @EqualsAndHashCode.Include
        private Map<String, List<GameProfile.Property>> staticProperties() {
            // Vanilla preserves order only within each property name.
            return getProfile().getProperties().stream().collect(Collectors.groupingBy(GameProfile.Property::getName));
        }
    }
}
