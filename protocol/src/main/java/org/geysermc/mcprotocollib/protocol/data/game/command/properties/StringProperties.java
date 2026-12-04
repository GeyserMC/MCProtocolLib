package org.geysermc.mcprotocollib.protocol.data.game.command.properties;

public enum StringProperties implements CommandProperties {
    SINGLE,
    QUOTED,
    GREEDY;

    public static final StringProperties[] VALUES = values();

    public static StringProperties from(int id) {
        return VALUES[id];
    }
}
