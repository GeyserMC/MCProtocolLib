package org.geysermc.mcprotocollib.protocol.data.game.item.component;

import lombok.Builder;
import lombok.Data;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;

@Data
public class PotionContents {
    private final int potionId;
    private final OptionalInt customColor;
    private final List<MobEffectInstance> customEffects;
    private final @Nullable String customName;

    @Builder(toBuilder = true)
    public PotionContents(int potionId, OptionalInt customColor, List<MobEffectInstance> customEffects, @Nullable String customName) {
        this.potionId = potionId;
        this.customColor = Objects.requireNonNull(customColor, "customColor");
        this.customEffects = List.copyOf(customEffects);
        this.customName = customName;
    }

    public static class PotionContentsBuilder {
        private OptionalInt customColor = OptionalInt.empty();
    }
}
