package org.geysermc.mcprotocollib.protocol.data.game.entity.player;

public enum PlayerState {
    STOP_SLEEPING,
    START_SPRINTING,
    STOP_SPRINTING,
    START_RIDING_JUMP,
    STOP_RIDING_JUMP,
    OPEN_INVENTORY,
    START_FALL_FLYING;

    private static final PlayerState[] VALUES = values();

    public static PlayerState from(int id) {
        return VALUES[id];
    }
}
