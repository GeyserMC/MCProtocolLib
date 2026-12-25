package org.geysermc.mcprotocollib.protocol.packet.login.serverbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;

import java.security.PublicKey;

@Data
@AllArgsConstructor
public class ServerboundKeyPacket implements MinecraftPacket {
    private final PublicKey clientKey;
    private final byte[] signature;

    public ServerboundKeyPacket(ByteBuf in) {
        this.clientKey = MinecraftTypes.readX509XDHPublicKey(in);
        this.signature = MinecraftTypes.readFixedSizeByteArray(in, 32);
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeX509XDHPublicKey(out, this.clientKey);
        MinecraftTypes.writeFixedSizeByteArray(out, this.signature, 32);
    }
}
