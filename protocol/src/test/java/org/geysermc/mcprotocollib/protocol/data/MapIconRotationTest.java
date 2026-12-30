package org.geysermc.mcprotocollib.protocol.data;

import org.geysermc.mcprotocollib.protocol.data.game.level.map.MapIcon;
import org.geysermc.mcprotocollib.protocol.data.game.level.map.MapIconType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapIconRotationTest {
    @Test
    void wrapRotationInBothDirections() {
        assertEquals(15, new MapIcon(0, 0, MapIconType.PLAYER, -1, null).getIconRotation());
        assertEquals(1, new MapIcon(0, 0, MapIconType.PLAYER, 17, null).getIconRotation());
    }
}
