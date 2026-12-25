package org.geysermc.mcprotocollib.protocol.packet.login.serverbound;

import io.netty.buffer.ByteBuf;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;

public class ServerboundOptionsAppliedPacket implements MinecraftPacket {
    public static final ServerboundOptionsAppliedPacket INSTANCE = new ServerboundOptionsAppliedPacket();

    private ServerboundOptionsAppliedPacket() {}

    @Override
    public void serialize(ByteBuf buf) {
        // no-op
    }
}
