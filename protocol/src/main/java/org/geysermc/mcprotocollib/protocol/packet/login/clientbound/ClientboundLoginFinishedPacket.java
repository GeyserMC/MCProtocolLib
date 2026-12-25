package org.geysermc.mcprotocollib.protocol.packet.login.clientbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.packet.login.ConnectionOptionsPacket;

import java.util.UUID;

@Data
@With
@AllArgsConstructor
public class ClientboundLoginFinishedPacket implements ConnectionOptionsPacket {
    private final GameProfile profile;
    private final UUID sessionId;
    private final byte options;

    public ClientboundLoginFinishedPacket(ByteBuf in) {
        this.profile = MinecraftTypes.readStaticGameProfile(in);
        this.sessionId = MinecraftTypes.readUUID(in);
        this.options = in.readByte();
    }

    @Override
    public void serialize(ByteBuf out) {
        MinecraftTypes.writeStaticGameProfile(out, this.profile);
        MinecraftTypes.writeUUID(out, this.sessionId);
        out.writeByte(options);
    }

    @Override
    public boolean isTerminal() {
        return true;
    }
}
