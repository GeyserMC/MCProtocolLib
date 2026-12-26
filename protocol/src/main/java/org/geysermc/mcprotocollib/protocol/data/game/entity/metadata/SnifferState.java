package org.geysermc.mcprotocollib.protocol.data.game.entity.metadata;

public enum SnifferState {
    IDLING,
    FEELING_HAPPY,
    SCENTING,
    SNIFFING,
    SEARCHING,
    DIGGING,
    RISING;

    private static final SnifferState[] VALUES = values();

    public static SnifferState from(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : IDLING;
    }
}
