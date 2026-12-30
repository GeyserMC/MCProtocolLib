package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnknownLevelEventTest {
    @Test
    void comparesUnknownEventsById() {
        Set<LevelEvent> events = Set.of(new UnknownLevelEvent(1));
        assertTrue(events.contains(new UnknownLevelEvent(1)));
        assertFalse(events.contains(new UnknownLevelEvent(2)));
    }
}
