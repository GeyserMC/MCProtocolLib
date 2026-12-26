package org.geysermc.mcprotocollib.protocol.data.game.entity.attribute;

public enum ModifierOperation {
    ADD,
    ADD_MULTIPLIED_BASE,
    ADD_MULTIPLIED_TOTAL;

    private static final ModifierOperation[] VALUES = values();

    public static ModifierOperation from(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : ADD;
    }
}
