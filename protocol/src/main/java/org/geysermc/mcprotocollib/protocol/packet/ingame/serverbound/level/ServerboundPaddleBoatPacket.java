package org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;

@Data
@With
@AllArgsConstructor
public class ServerboundPaddleBoatPacket implements MinecraftPacket {
    private final boolean leftPaddleTurning;
    private final boolean rightPaddleTurning;

    public ServerboundPaddleBoatPacket(ByteBuf in) {
        this.leftPaddleTurning = in.readBoolean();
        this.rightPaddleTurning = in.readBoolean();
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeBoolean(this.leftPaddleTurning);
        out.writeBoolean(this.rightPaddleTurning);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
