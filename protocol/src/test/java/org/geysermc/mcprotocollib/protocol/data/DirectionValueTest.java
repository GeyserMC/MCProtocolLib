package org.geysermc.mcprotocollib.protocol.data;

import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DirectionValueTest {
    @Test
    void wrapByAbsoluteRemainder() {
        assertEquals(Direction.EAST, Direction.from(-1));
        assertEquals(Direction.UP, Direction.from3DDataValue(-1));
        assertEquals(Direction.NORTH, Direction.from3DDataValue(8));
        assertEquals(Direction.SOUTH, Direction.from3DDataValue(255));
        assertEquals(Direction.NORTH, Direction.from3DDataValue(Integer.MIN_VALUE));
    }
}
