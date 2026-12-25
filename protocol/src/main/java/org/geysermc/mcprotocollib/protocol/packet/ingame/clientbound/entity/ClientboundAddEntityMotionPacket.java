package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.cloudburstmc.math.vector.Vector3d;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;

@Data
@With
@AllArgsConstructor
public class ClientboundAddEntityMotionPacket implements MinecraftPacket {
    private final int id;
    private final Vector3d impulse;

    public ClientboundAddEntityMotionPacket(ByteBuf in) {
        this.id = MinecraftTypes.readVarInt(in);
        this.impulse = MinecraftTypes.readLpVec3(in);
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeVarInt(out, this.id);
        MinecraftTypes.writeLpVec3(out, this.impulse);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
