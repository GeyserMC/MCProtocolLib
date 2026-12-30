package org.geysermc.mcprotocollib.protocol.data.game.level.event;

public enum TrialSpawnerFlameData implements LevelEventData {
    NORMAL,
    OMINOUS;

    private static final TrialSpawnerFlameData[] VALUES = values();

    public static TrialSpawnerFlameData from(int id) {
        return VALUES[id];
    }
}
