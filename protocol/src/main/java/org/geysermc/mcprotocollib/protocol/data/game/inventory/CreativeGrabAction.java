package org.geysermc.mcprotocollib.protocol.data.game.inventory;

public enum CreativeGrabAction implements ContainerAction {
    LEFT_CLICK,
    RIGHT_CLICK,
    GRAB;

    public int getId() {
        return this.ordinal();
    }

    private static final CreativeGrabAction[] VALUES = values();

    public static CreativeGrabAction from(int id) {
        return VALUES[id];
    }
}
