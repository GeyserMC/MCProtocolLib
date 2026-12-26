package org.geysermc.mcprotocollib.protocol.data.game.level.map;

import lombok.Data;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

@Data
public class MapIcon {
    private final int centerX;
    private final int centerZ;
    private final MapIconType iconType;
    private final int iconRotation;
    private final @Nullable Component displayName;

    public MapIcon(int centerX, int centerZ, MapIconType iconType, int iconRotation, @Nullable Component displayName) {
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.iconType = iconType;
        this.iconRotation = iconRotation & 15;
        this.displayName = displayName;
    }
}
