package org.geysermc.mcprotocollib.protocol.data.game.entity.metadata;

import lombok.Data;
import net.kyori.adventure.key.Key;
import org.cloudburstmc.math.vector.Vector3i;

@Data
public class GlobalPos {
    private final Key dimension;
    private final Vector3i position;

    public int getX() {
        return position.getX();
    }

    public int getY() {
        return position.getY();
    }

    public int getZ() {
        return position.getZ();
    }
}
