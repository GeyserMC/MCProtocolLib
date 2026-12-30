package org.geysermc.mcprotocollib.protocol.data.game.item.component;

import lombok.Builder;
import lombok.Value;
import lombok.experimental.Accessors;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

@Value
@Accessors(fluent = true)
public class TooltipDisplay {
    boolean splitLines;
    boolean hideTooltip;
    Set<DataComponentType<?>> hiddenComponents;

    @Builder(toBuilder = true)
    public TooltipDisplay(boolean splitLines, boolean hideTooltip, Collection<? extends DataComponentType<?>> hiddenComponents) {
        this.splitLines = splitLines;
        this.hideTooltip = hideTooltip;
        this.hiddenComponents = Collections.unmodifiableSet(new LinkedHashSet<>(hiddenComponents));
    }
}
