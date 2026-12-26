package org.geysermc.mcprotocollib.protocol.data.game.inventory;

public enum FillStackAction implements ContainerAction {
    FILL,
    FILL_REVERSE;

    public int getId() {
        return this.ordinal();
    }

    private static final FillStackAction[] VALUES = values();

    public static FillStackAction from(int id) {
        return VALUES[id];
    }
}
