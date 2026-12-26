package org.geysermc.mcprotocollib.protocol.data.game.entity.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.With;
import net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.TextureModel;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Data
@With
@AllArgsConstructor
public class ResolvableProfile {
    private final GameProfile profile;
    private final @Nullable Key body;
    private final @Nullable Key cape;
    private final @Nullable Key elytra;
    private final @Nullable TextureModel model;
    private final boolean partial;

    @EqualsAndHashCode.Include
    private List<GameProfile.Property> properties() {
        return this.profile.getProperties();
    }

    public ResolvableProfile(GameProfile profile) {
        this(profile, null, null, null, null, !profile.isComplete());
    }

    /**
     * A partial profile needs a lookup only when it has exactly one identifier and no properties.
     */
    public boolean isDynamic() {
        return this.partial && this.profile.getProperties().isEmpty()
                && (this.profile.getName() != null) != (this.profile.getId() != null);
    }

    /**
     * @deprecated Use {@link #withPartial(boolean)} to select the wire format.
     */
    @Deprecated
    public ResolvableProfile withDynamic(boolean dynamic) {
        return this.withPartial(dynamic);
    }
}
