package org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerAction;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerActionType;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.DropItemAction;
import org.geysermc.mcprotocollib.protocol.data.game.item.HashedStack;
import org.jspecify.annotations.Nullable;

import java.util.Map;

@Data
@With
public class ServerboundContainerClickPacket implements MinecraftPacket {
    private static final int MAX_CHANGED_SLOTS = 128;
    public static final int CLICK_OUTSIDE_NOT_HOLDING_SLOT = -999;

    private final int containerId;
    private final int stateId;
    private final int slot;
    private final ContainerActionType action;
    private final ContainerAction param;
    private final @Nullable HashedStack carriedItem;
    private final Int2ObjectMap<@Nullable HashedStack> changedSlots;

    public ServerboundContainerClickPacket(int containerId, int stateId, int slot,
                                           ContainerActionType action, ContainerAction param,
                                           @Nullable HashedStack carriedItem, Map<Integer, @Nullable HashedStack> changedSlots) {
        this(containerId, stateId, slot, action, param, carriedItem, new Int2ObjectOpenHashMap<>(changedSlots));
    }

    public ServerboundContainerClickPacket(int containerId, int stateId, int slot,
                                           ContainerActionType action, ContainerAction param,
                                           @Nullable HashedStack carriedItem, Int2ObjectMap<@Nullable HashedStack> changedSlots) {
        if ((param == DropItemAction.LEFT_CLICK_OUTSIDE_NOT_HOLDING || param == DropItemAction.RIGHT_CLICK_OUTSIDE_NOT_HOLDING)
                && slot != CLICK_OUTSIDE_NOT_HOLDING_SLOT) {
            throw new IllegalArgumentException("Slot must be " + CLICK_OUTSIDE_NOT_HOLDING_SLOT
                    + " with param LEFT_CLICK_OUTSIDE_NOT_HOLDING or RIGHT_CLICK_OUTSIDE_NOT_HOLDING");
        }

        this.containerId = containerId;
        this.stateId = stateId;
        this.slot = slot;
        this.action = action;
        this.param = param;
        this.carriedItem = carriedItem;
        this.changedSlots = changedSlots;
    }

    public ServerboundContainerClickPacket(ByteBuf in) {
        this.containerId = MinecraftTypes.readVarInt(in);
        this.stateId = MinecraftTypes.readVarInt(in);
        this.slot = in.readShort();
        byte param = in.readByte();
        this.action = ContainerActionType.from(in.readByte());
        this.param = this.action.actionFrom(param, this.slot);

        int changedItemsSize = MinecraftTypes.readCount(in, 3);
        checkChangedSlotCount(changedItemsSize);
        this.changedSlots = new Int2ObjectOpenHashMap<>(changedItemsSize);
        for (int i = 0; i < changedItemsSize; i++) {
            int key = in.readShort();
            HashedStack value = MinecraftTypes.readNullable(in, MinecraftTypes::readHashedStack);
            this.changedSlots.put(key, value);
        }

        this.carriedItem = MinecraftTypes.readNullable(in, MinecraftTypes::readHashedStack);
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeVarInt(out, this.containerId);
        MinecraftTypes.writeVarInt(out, this.stateId);
        out.writeShort(this.slot);

        int param = this.param.getId();
        if (this.action == ContainerActionType.DROP_ITEM) {
            param %= 2;
        }

        out.writeByte(param);
        out.writeByte(this.action.ordinal());

        checkChangedSlotCount(this.changedSlots.size());
        MinecraftTypes.writeVarInt(out, this.changedSlots.size());
        for (Int2ObjectMap.Entry<HashedStack> pair : this.changedSlots.int2ObjectEntrySet()) {
            out.writeShort(pair.getIntKey());
            MinecraftTypes.writeNullable(out, pair.getValue(), MinecraftTypes::writeHashedStack);
        }

        MinecraftTypes.writeNullable(out, this.carriedItem, MinecraftTypes::writeHashedStack);
    }

    private static void checkChangedSlotCount(int count) {
        if (count < 0 || count > MAX_CHANGED_SLOTS) {
            throw new IllegalArgumentException("Invalid changed slot count: " + count);
        }
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
