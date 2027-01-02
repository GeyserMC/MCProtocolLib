package org.geysermc.mcprotocollib.protocol.data.game.inventory;

public record CreativeGrabAction(byte button) implements ContainerAction {
    public static final CreativeGrabAction GRAB = new CreativeGrabAction((byte) 2);

    @Override
    public int getId() {
        return this.button;
    }
}
