package org.geysermc.mcprotocollib.protocol.data.game.inventory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreativeGrabActionTest {
    @Test
    void preservesKeyboardAndMouseButtons() {
        for (CreativeGrabAction button : CreativeGrabAction.values()) {
            assertEquals(button, ContainerActionType.CREATIVE_GRAB_MAX_STACK.actionFrom(button.getId(), 5));
        }
        assertEquals(ClickItemAction.LEFT_CLICK.getId(), CreativeGrabAction.LEFT_CLICK.getId());
        assertEquals(ClickItemAction.RIGHT_CLICK.getId(), CreativeGrabAction.RIGHT_CLICK.getId());
        assertEquals(2, CreativeGrabAction.GRAB.getId());
    }
}
