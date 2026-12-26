package org.geysermc.mcprotocollib.protocol.data.game.item.component;

import lombok.Builder;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Builder(toBuilder = true)
public record TooltipDisplay(boolean splitLines, boolean hideTooltip, List<DataComponentType<?>> hiddenComponents) {
    public TooltipDisplay(boolean splitLines, boolean hideTooltip, List<DataComponentType<?>> hiddenComponents) {
        this.splitLines = splitLines;
        this.hideTooltip = hideTooltip;
        this.hiddenComponents = List.copyOf(new LinkedHashSet<>(hiddenComponents));
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof TooltipDisplay other
                && this.splitLines == other.splitLines
                && this.hideTooltip == other.hideTooltip
                && this.hiddenComponents.size() == other.hiddenComponents.size()
                && this.hiddenComponents.containsAll(other.hiddenComponents);
    }

    @Override
    public int hashCode() {
        int result = 31 * Boolean.hashCode(this.splitLines) + Boolean.hashCode(this.hideTooltip);
        return 31 * result + Set.copyOf(this.hiddenComponents).hashCode();
    }
}
