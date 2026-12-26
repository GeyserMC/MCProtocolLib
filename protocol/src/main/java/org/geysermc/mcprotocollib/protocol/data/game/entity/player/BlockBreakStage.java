package org.geysermc.mcprotocollib.protocol.data.game.entity.player;

public enum BlockBreakStage {
    STAGE_1,
    STAGE_2,
    STAGE_3,
    STAGE_4,
    STAGE_5,
    STAGE_6,
    STAGE_7,
    STAGE_8,
    STAGE_9,
    STAGE_10,
    RESET;

    /**
     * All stages, excluding reset
     */
    public static final BlockBreakStage[] STAGES;

    public static BlockBreakStage fromProgress(int progress) {
        return progress >= 0 && progress < STAGES.length ? STAGES[progress] : RESET;
    }

    public int getProgress() {
        return this == RESET ? 255 : this.ordinal();
    }

    static {
        BlockBreakStage[] allValues = values();
        STAGES = new BlockBreakStage[allValues.length - 1];
        System.arraycopy(allValues, 0, STAGES, 0, 10);
    }
}
