package org.geysermc.mcprotocollib.protocol.data.game.entity.metadata;

public enum ArmadilloState {
    IDLE,
    ROLLING,
    SCARED,
    UNROLLING;

    private static final ArmadilloState[] VALUES = values();

    public static ArmadilloState from(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : IDLE;
    }
}
