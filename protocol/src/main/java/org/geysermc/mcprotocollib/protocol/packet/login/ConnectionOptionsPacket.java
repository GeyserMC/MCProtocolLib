package org.geysermc.mcprotocollib.protocol.packet.login;

import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;

public interface ConnectionOptionsPacket extends MinecraftPacket {

    default boolean isEncryption() {
        return (getOptions() & 0b1) != 0;
    }

    default boolean isCompression() {
        return (getOptions() & 0b10) != 0;
    }

    static byte create(boolean encryption, boolean compression) {
        return (byte) ((encryption ? 0b01 : 0b00) | (compression ? 0b10 : 0b00));
    }

    byte getOptions();
}
