package org.geysermc.mcprotocollib.protocol.data.game.entity.player;

import org.geysermc.mcprotocollib.protocol.data.game.level.notify.GameEventValue;
import org.jspecify.annotations.Nullable;

public enum GameMode implements GameEventValue {
    SURVIVAL,
    CREATIVE,
    ADVENTURE,
    SPECTATOR;

    private static final GameMode[] VALUES = values();

    public static GameMode byId(int id) {
        // Yes, the way this is read is intentional. Don't remove it. As of 1.19.3.
        // If the BY_ID field still exists in the vanilla sources, don't remove this.
        return id >= 0 && id < VALUES.length ? VALUES[id] : VALUES[0];
    }

    /**
     * Reads an optional game mode, encoded as 0 for none and id + 1 otherwise. As of 26.3.
     */
    public static @Nullable GameMode byOptionalId(int id) {
        return id == 0 ? null : byId(id - 1);
    }

    public static int toOptionalId(@Nullable GameMode gameMode) {
        return gameMode == null ? 0 : gameMode.ordinal() + 1;
    }
}
