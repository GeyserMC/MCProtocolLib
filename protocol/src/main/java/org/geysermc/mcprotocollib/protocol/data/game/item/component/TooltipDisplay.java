package org.geysermc.mcprotocollib.protocol.data.game.item.component;

import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
public record TooltipDisplay(boolean splitLines, boolean hideTooltip, List<DataComponentType<?>> hiddenComponents) {
    public TooltipDisplay(boolean splitLines, boolean hideTooltip, List<DataComponentType<?>> hiddenComponents) {
        this.splitLines = splitLines;
        this.hideTooltip = hideTooltip;
        this.hiddenComponents = List.copyOf(hiddenComponents);
    }
}
