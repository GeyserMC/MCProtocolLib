package org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;

@Data
@With
@AllArgsConstructor
public class ServerboundCommandSuggestionPacket implements MinecraftPacket {
    private static final int MAX_COMMAND_LENGTH = 32500;

    private final int transactionId;
    private final String text;

    public ServerboundCommandSuggestionPacket(ByteBuf in) {
        this.transactionId = MinecraftTypes.readVarInt(in);
        this.text = MinecraftTypes.readString(in, MAX_COMMAND_LENGTH);
    }

    @Override
    public void serialize(ByteBuf out) {
        if (this.text.length() > MAX_COMMAND_LENGTH) {
            throw new IllegalArgumentException("Command exceeds " + MAX_COMMAND_LENGTH + " characters");
        }
        MinecraftTypes.writeVarInt(out, this.transactionId);
        MinecraftTypes.writeString(out, this.text);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
