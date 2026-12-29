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
    private final String name;

    public ClientboundSetDisplayObjectivePacket(ScoreboardPosition position, @Nullable String name) {
        this.position = position;
        this.name = name == null ? "" : name;
    }

    /**
     * Returns the objective name, or null when the display slot should be cleared.
     * {@link #getName()} returns the wire value, which is empty for a cleared slot.
     */
    public @Nullable String getObjectiveName() {
        return this.name.isEmpty() ? null : this.name;
    }

    public ClientboundSetDisplayObjectivePacket(ByteBuf in) {
        this.position = ScoreboardPosition.from(MinecraftTypes.readVarInt(in));
        this.name = MinecraftTypes.readString(in);
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeVarInt(out, this.position.ordinal());
        MinecraftTypes.writeString(out, this.name);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
