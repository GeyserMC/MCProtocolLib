package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import lombok.Data;
import lombok.With;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.BlockBreakStage;

@Data
@With
public class ClientboundBlockDestructionPacket implements MinecraftPacket {
    private final int breakerEntityId;
    private final Vector3i position;
    private final int progress;

    public ClientboundBlockDestructionPacket(int breakerEntityId, Vector3i position, int progress) {
        if (progress < 0 || progress > 255) {
            throw new IllegalArgumentException("Progress must fit in an unsigned byte");
        }
        this.breakerEntityId = breakerEntityId;
        this.position = position;
        this.progress = progress;
    }

    public ClientboundBlockDestructionPacket(int breakerEntityId, Vector3i position, BlockBreakStage stage) {
        this(breakerEntityId, position, stage.getProgress());
    }

    public BlockBreakStage getStage() {
        return BlockBreakStage.fromProgress(this.progress);
    }

    public ClientboundBlockDestructionPacket withStage(BlockBreakStage stage) {
        return stage == getStage() ? this : withProgress(stage.getProgress());
    }

    public ClientboundBlockDestructionPacket(ByteBuf in) {
        this.breakerEntityId = MinecraftTypes.readVarInt(in);
        this.position = MinecraftTypes.readPosition(in);
        this.progress = in.readUnsignedByte();
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeVarInt(out, this.breakerEntityId);
        MinecraftTypes.writePosition(out, this.position);
        out.writeByte(this.progress);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
