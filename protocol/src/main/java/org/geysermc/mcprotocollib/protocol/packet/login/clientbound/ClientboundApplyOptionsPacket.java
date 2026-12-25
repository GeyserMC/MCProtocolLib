package org.geysermc.mcprotocollib.protocol.packet.login.clientbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.packet.login.ConnectionOptionsPacket;

@Data
@With
@AllArgsConstructor
public class ClientboundApplyOptionsPacket implements ConnectionOptionsPacket {
    private final byte options;

    public ClientboundApplyOptionsPacket(ByteBuf in) {
        options = in.readByte();
    }

    @Override
    public void serialize(ByteBuf buf) {
        buf.writeByte(options);
    }
}
