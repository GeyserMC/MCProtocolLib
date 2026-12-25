package org.geysermc.mcprotocollib.protocol.data.game;

import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

public record KeyHolder(@Nullable Key key, @Nullable Object value) {

    public KeyHolder {
        if ((key == null && value == null) || (key != null && value != null)) {
            throw new IllegalStateException("Either key or value must be present, not both or none!");
        }
    }
}
