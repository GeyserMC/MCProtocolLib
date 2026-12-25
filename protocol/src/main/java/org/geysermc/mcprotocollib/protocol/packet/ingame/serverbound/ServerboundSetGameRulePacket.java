package org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound;

import io.netty.buffer.ByteBuf;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;

import java.util.HashMap;
import java.util.Map;

@Data
@With
public class ServerboundSetGameRulePacket implements MinecraftPacket {
    private final Map<Integer, String> entries;

    public ServerboundSetGameRulePacket(Map<Integer, String> entries) {
        this.entries = Map.copyOf(entries);
    }

    public ServerboundSetGameRulePacket(ByteBuf in) {
        this.entries = new HashMap<>();
        int size = MinecraftTypes.readVarInt(in);
        for (int i = 0; i < size; i++) {
            this.entries.put(MinecraftTypes.readVarInt(in), MinecraftTypes.readString(in));
        }
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeVarInt(out, this.entries.size());
        for (Map.Entry<Integer, String> entry : this.entries.entrySet()) {
            MinecraftTypes.writeVarInt(out, entry.getKey());
            MinecraftTypes.writeString(out, entry.getValue());
        }
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
