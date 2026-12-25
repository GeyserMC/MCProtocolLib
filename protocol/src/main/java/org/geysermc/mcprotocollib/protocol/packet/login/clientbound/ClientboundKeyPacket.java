package org.geysermc.mcprotocollib.protocol.packet.login.clientbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;

import java.security.PublicKey;

@Data
@With
@AllArgsConstructor
public class ClientboundKeyPacket implements MinecraftPacket {
    private final long salt;
    private final String serverId;
    private final PublicKey serverKey;
    private final boolean shouldAuthenticate;

    public ClientboundKeyPacket(ByteBuf in) {
        this.salt = in.readLong();
        this.serverId = MinecraftTypes.readString(in, 20);
        this.serverKey = MinecraftTypes.readX509XDHPublicKey(in);
        this.shouldAuthenticate = in.readBoolean();
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeLong(this.salt);
        MinecraftTypes.writeString(out, this.serverId);
        MinecraftTypes.writeX509XDHPublicKey(out, this.serverKey);
        out.writeBoolean(this.shouldAuthenticate);
    }
}
