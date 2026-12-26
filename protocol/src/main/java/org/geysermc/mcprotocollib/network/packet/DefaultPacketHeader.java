package org.geysermc.mcprotocollib.network.packet;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.CorruptedFrameException;
import io.netty.handler.codec.EncoderException;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;

/**
 * The default packet header, using a varint packet length and id.
 */
public class DefaultPacketHeader implements PacketHeader {
    @Override
    public boolean isLengthVariable() {
        return true;
    }

    @Override
    public int getLengthSize() {
        return 3;
    }

    @Override
    public int getLengthSize(int length) {
        if ((length & -128) == 0) {
            return 1;
        } else if ((length & -16384) == 0) {
            return 2;
        } else if ((length & -2097152) == 0) {
            return 3;
        } else {
            throw new EncoderException("Frame length exceeds 21 bits: " + length);
        }
    }

    @Override
    public int readLength(ByteBuf buf, int available) {
        int length = 0;
        for (int i = 0; i < getLengthSize(); i++) {
            byte value = buf.readByte();
            length |= (value & 0x7F) << (7 * i);
            if (value >= 0) {
                if (length == 0) {
                    throw new CorruptedFrameException("Empty frame");
                }
                return length;
            }
        }
        throw new CorruptedFrameException("Frame length exceeds 21 bits");
    }

    @Override
    public void writeLength(ByteBuf buf, int length) {
        if (length < 0 || length > 0x1FFFFF) {
            throw new EncoderException("Frame length exceeds 21 bits: " + length);
        }
        MinecraftTypes.writeVarInt(buf, length);
    }

    @Override
    public int readPacketId(ByteBuf buf) {
        return MinecraftTypes.readVarInt(buf);
    }

    @Override
    public void writePacketId(ByteBuf buf, int packetId) {
        MinecraftTypes.writeVarInt(buf, packetId);
    }
}
