package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BiomePaletteTest {
    @ParameterizedTest
    @ValueSource(ints = {1, 3, 4, 5, 8, 9})
    void decodeConsecutiveSections(int bits) {
        ByteBuf buf = Unpooled.buffer();
        try {
            // Construct the wire layout independently of the palette writer.
            buf.writeZero(6); // Block and fluid counts, singleton air palette
            buf.writeByte(bits);
            if (bits <= 8) {
                buf.writeByte(2).writeByte(22).writeByte(58);
            }

            int perLong = 64 / bits;
            int target = (12 << 8) | (7 << 4) | 3;
            for (int start = 0; start < 4096; start += perLong) {
                long word = 0;
                for (int j = 0; j < perLong && start + j < 4096; j++) {
                    boolean special = start + j == target;
                    long value = bits <= 8 ? (special ? 1 : 0) : (special ? 300 : 22);
                    word |= value << (j * bits);
                }
                buf.writeLong(word);
            }
            int boundary = buf.writerIndex();
            buf.writeZero(7).writeByte(17); // Next section has a singleton biome

            DataPalette biomes = MinecraftTypes.readChunkSection(buf, 1000, 512).getBiomeData();
            assertEquals(boundary, buf.readerIndex());
            assertEquals(bits <= 8 ? 58 : 300, biomes.get(3, 12, 7));
            assertEquals(22, biomes.get(3, 12, 6));
            assertEquals(22, biomes.get(15, 15, 15));
            assertEquals(17, MinecraftTypes.readChunkSection(buf, 1000, 512).getBiomeData().get(0, 0, 0));
            assertFalse(buf.isReadable());
        } finally {
            buf.release();
        }
    }
}
