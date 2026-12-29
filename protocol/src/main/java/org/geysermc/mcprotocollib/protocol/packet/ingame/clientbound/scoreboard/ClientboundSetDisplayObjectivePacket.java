package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard;

import io.netty.buffer.ByteBuf;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;
import org.jspecify.annotations.Nullable;

@Data
@With
public class ClientboundSetDisplayObjectivePacket implements MinecraftPacket {
    private final ScoreboardPosition position;
    /** Null clears the display slot. */
    private final @Nullable String name;

    public ClientboundSetDisplayObjectivePacket(ScoreboardPosition position, @Nullable String name) {
        this.position = position;
        this.name = name == null || name.isEmpty() ? null : name;
    }

    public ClientboundSetDisplayObjectivePacket(ByteBuf in) {
        this(ScoreboardPosition.from(MinecraftTypes.readVarInt(in)), MinecraftTypes.readString(in));
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeVarInt(out, this.position.ordinal());
        MinecraftTypes.writeString(out, this.name == null ? "" : this.name);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
