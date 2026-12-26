package org.geysermc.mcprotocollib.protocol.data.game.level.notify;

public enum EnterCreditsValue implements GameEventValue {
    /** @deprecated The server only sends WIN_GAME to show the credits. */
    @Deprecated
    SEEN_BEFORE,
    FIRST_TIME;

    /** @deprecated The event parameter no longer controls the credits screen. */
    @Deprecated
    public static EnterCreditsValue from(int id) {
        return FIRST_TIME;
    }
}
