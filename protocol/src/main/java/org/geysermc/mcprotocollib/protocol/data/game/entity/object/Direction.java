package org.geysermc.mcprotocollib.protocol.data.game.entity.object;

import lombok.Getter;

public enum Direction implements ObjectData {
    DOWN(-1),
    UP(-1),
    NORTH(2),
    SOUTH(0),
    WEST(1),
    EAST(3);

    @Getter
    private final int horizontalIndex;

    Direction(int horizontalIndex) {
        this.horizontalIndex = horizontalIndex;
    }

    private static final Direction[] HORIZONTAL_VALUES = {SOUTH, WEST, NORTH, EAST};
    public static final Direction[] VALUES = values();

    public static Direction getByHorizontalIndex(int index) {
        return HORIZONTAL_VALUES[Math.abs(index % HORIZONTAL_VALUES.length)];
    }

    public static Direction from3DDataValue(int id) {
        return VALUES[Math.abs(id % VALUES.length)];
    }

    /** The stream codec wraps negative IDs differently from packed 3D data. */
    public static Direction from(int id) {
        return VALUES[Math.floorMod(id, VALUES.length)];
    }
}
