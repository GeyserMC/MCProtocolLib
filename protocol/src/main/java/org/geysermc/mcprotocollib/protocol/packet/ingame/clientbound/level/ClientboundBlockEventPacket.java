package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.WobbleStyle;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.BellValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.BellValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.BlockValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.BlockValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.ChestValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.ChestValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.DecoratedPotValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.DecoratedPotValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.EndGatewayValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.EndGatewayValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.GenericBlockValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.GenericBlockValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.MobSpawnerValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.MobSpawnerValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.NoteBlockValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.NoteBlockValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PistonValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PistonValueType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PotentSulfurValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.value.PotentSulfurValueType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Data
@With
@AllArgsConstructor
public class ClientboundBlockEventPacket implements MinecraftPacket {
    // Do we really want these hardcoded values?
    private static final int NOTE_BLOCK = 118;
    private static final int STICKY_PISTON = 138;
    private static final int PISTON = 149;
    private static final int MOB_SPAWNER = 242;
    private static final int CHEST = 245;
    private static final int ENDER_CHEST = 455;
    private static final int TRAPPED_CHEST = 527;
    private static final int END_GATEWAY = 734;
    private static final int SHULKER_BOX_LOWER = 745;
    private static final int SHULKER_BOX_HIGHER = 761;
    private static final int BELL = 948;
    private static final int COPPER_CHEST_LOWER = 1222;
    private static final int COPPER_CHEST_HIGHER = 1229;
    private static final int DECORATED_POT = 1298;
    private static final int POTENT_SULFUR = 1100;
    private static final Logger log = LoggerFactory.getLogger(ClientboundBlockEventPacket.class);

    private final Vector3i position;
    private final int rawType;
    private final int rawValue;
    private @Nullable BlockValueType type;
    private @Nullable BlockValue value;
    private final int blockId;

    public ClientboundBlockEventPacket(ByteBuf in) {
        this.position = MinecraftTypes.readPosition(in);
        this.rawType = in.readUnsignedByte();
        this.rawValue = in.readUnsignedByte();
        this.blockId = MinecraftTypes.readVarInt(in);

        // TODO: Handle this in MinecraftTypes
        try {
            if (this.blockId == NOTE_BLOCK) {
                this.type = NoteBlockValueType.from(rawType);
                this.value = new NoteBlockValue();
            } else if (this.blockId == STICKY_PISTON || this.blockId == PISTON) {
                this.type = PistonValueType.from(rawType);
                this.value = new PistonValue(Direction.from(Math.abs((rawValue & 7) % 6)));
            } else if (this.blockId == MOB_SPAWNER) {
                this.type = MobSpawnerValueType.from(rawType - 1);
                this.value = new MobSpawnerValue();
            } else if (this.blockId == CHEST || this.blockId == ENDER_CHEST || this.blockId == TRAPPED_CHEST
                || (this.blockId >= SHULKER_BOX_LOWER && this.blockId <= SHULKER_BOX_HIGHER)
                || (this.blockId >= COPPER_CHEST_LOWER && this.blockId <= COPPER_CHEST_HIGHER)) {
                this.type = ChestValueType.from(rawType - 1);
                this.value = new ChestValue(rawValue);
            } else if (this.blockId == END_GATEWAY) {
                this.type = EndGatewayValueType.from(rawType - 1);
                this.value = new EndGatewayValue();
            } else if (this.blockId == POTENT_SULFUR) {
                this.type = PotentSulfurValueType.START_ERUPTION;
                this.value = new PotentSulfurValue();
            } else if (this.blockId == BELL) {
                this.type = BellValueType.from(rawType - 1);
                this.value = new BellValue(Direction.from(Math.abs(rawValue % 6)));
            } else if (this.blockId == DECORATED_POT) {
                if (rawType == 1 && rawValue < WobbleStyle.values().length) {
                    this.type = DecoratedPotValueType.WOBBLE_STYLE;
                    this.value = new DecoratedPotValue(WobbleStyle.from(rawValue));
                }
            } else {
                this.type = GenericBlockValueType.from(rawType);
                this.value = new GenericBlockValue(rawValue);
            }
        } catch (Throwable t) {
            this.type = null;
            this.value = null;
            log.warn("Unable to deserialize type and value! Message: {} (block: {}, type: {}, value: {})", t.getMessage(), blockId, rawType, rawValue);
        }
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writePosition(out, this.position);
        out.writeByte(rawType);
        out.writeByte(rawValue);
        MinecraftTypes.writeVarInt(out, this.blockId);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
