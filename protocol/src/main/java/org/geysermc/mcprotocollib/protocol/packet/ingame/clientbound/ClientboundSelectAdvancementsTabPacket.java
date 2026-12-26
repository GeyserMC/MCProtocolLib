package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.jspecify.annotations.Nullable;

@Data
@With
@AllArgsConstructor
public class ClientboundSelectAdvancementsTabPacket implements MinecraftPacket {
    private final @Nullable Key tabId;

    public ClientboundSelectAdvancementsTabPacket(ByteBuf in) {
        this.tabId = MinecraftTypes.readNullable(in, MinecraftTypes::readResourceLocation);
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeNullable(out, this.tabId, MinecraftTypes::writeResourceLocation);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
