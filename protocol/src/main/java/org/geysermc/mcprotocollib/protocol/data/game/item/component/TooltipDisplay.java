package org.geysermc.mcprotocollib.protocol.data.game.item.component;

import lombok.Builder;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

@Builder(toBuilder = true)
public record TooltipDisplay(boolean splitLines, boolean hideTooltip, Set<DataComponentType<?>> hiddenComponents) {
    public TooltipDisplay {
        hiddenComponents = Collections.unmodifiableSet(new LinkedHashSet<>(hiddenComponents));
    }
}
