package org.geysermc.mcprotocollib.protocol.data.game.inventory;

import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerClickPacket;

public enum ContainerActionType {
    CLICK_ITEM {
        @Override
        public ContainerAction actionFrom(int param, int slot) {
            return ClickItemAction.from(param);
        }
    },
    SHIFT_CLICK_ITEM {
        @Override
        public ContainerAction actionFrom(int param, int slot) {
            return ShiftClickItemAction.from(param);
        }
    },
    MOVE_TO_HOTBAR_SLOT {
        @Override
        public ContainerAction actionFrom(int param, int slot) {
            return MoveToHotbarAction.from(param);
        }
    },
    CREATIVE_GRAB_MAX_STACK {
        @Override
        public ContainerAction actionFrom(int param, int slot) {
            return new CreativeGrabAction((byte) param);
        }
    },
    DROP_ITEM {
        @Override
        public ContainerAction actionFrom(int param, int slot) {
            return DropItemAction.from(param + (slot == ServerboundContainerClickPacket.CLICK_OUTSIDE_NOT_HOLDING_SLOT ? 2 : 0));
        }
    },
    SPREAD_ITEM {
        @Override
        public ContainerAction actionFrom(int param, int slot) {
            return SpreadItemAction.from(param);
        }
    },
    FILL_STACK {
        @Override
        public ContainerAction actionFrom(int param, int slot) {
            return FillStackAction.from(param);
        }
    };

    private static final ContainerActionType[] VALUES = values();

    public static ContainerActionType from(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : VALUES[0];
    }

    public abstract ContainerAction actionFrom(int param, int slot);
}
