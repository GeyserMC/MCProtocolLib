package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnknownLevelEventDataTest {
    @Test
    void comparesRawEventDataByValue() {
        Set<LevelEventData> values = Set.of(new UnknownLevelEventData(1));
        assertTrue(values.contains(new UnknownLevelEventData(1)));
        assertFalse(values.contains(new UnknownLevelEventData(2)));
    }
}
