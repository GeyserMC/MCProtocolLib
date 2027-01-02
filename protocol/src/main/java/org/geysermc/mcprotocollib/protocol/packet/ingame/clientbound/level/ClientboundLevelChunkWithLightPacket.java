package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.level.HeightmapTypes;
import org.geysermc.mcprotocollib.protocol.data.game.level.LightUpdateData;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityInfo;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

@Data
@With
@AllArgsConstructor
public class ClientboundLevelChunkWithLightPacket implements MinecraftPacket {
    private static final int MAX_CHUNK_SIZE = 2 * 1024 * 1024;

    private final int x;
    private final int z;
    private final byte [] chunkData;
    private final Map<HeightmapTypes, long[]> heightMaps;
    private final BlockEntityInfo [] blockEntities;
    private final LightUpdateData lightData;

    public ClientboundLevelChunkWithLightPacket(ByteBuf in) {
        this.x = in.readInt();
        this.z = in.readInt();

        this.heightMaps = new EnumMap<>(HeightmapTypes.class);
        int length = MinecraftTypes.readVarInt(in);
        for (int i = 0; i < length; i++) {
            int heightMap = MinecraftTypes.readVarInt(in);
            this.heightMaps.put(Objects.requireNonNull(HeightmapTypes.from(heightMap), "Received invalid heightmap: " + heightMap), MinecraftTypes.readLongArray(in));
        }

        this.chunkData = MinecraftTypes.readByteArray(in, MAX_CHUNK_SIZE);

        this.blockEntities = new BlockEntityInfo[MinecraftTypes.readCount(in, 1)];
        for (int i = 0; i < this.blockEntities.length; i++) {
            byte xz = in.readByte();
            int blockEntityX = (xz >> 4) & 15;
            int blockEntityZ = xz & 15;
            int blockEntityY = in.readShort();
            BlockEntityType type = MinecraftTypes.readBlockEntityType(in);
            NbtMap tag = MinecraftTypes.readCompoundTag(in);
            this.blockEntities[i] = new BlockEntityInfo(blockEntityX, blockEntityY, blockEntityZ, type, tag);
        }

        this.lightData = MinecraftTypes.readLightUpdateData(in);
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeInt(this.x);
        out.writeInt(this.z);

        MinecraftTypes.writeVarInt(out, this.heightMaps.size());
        for (Map.Entry<HeightmapTypes, long[]> entry : this.heightMaps.entrySet()) {
            MinecraftTypes.writeVarInt(out, entry.getKey().ordinal());
            MinecraftTypes.writeLongArray(out, entry.getValue());
        }

        MinecraftTypes.writeByteArray(out, this.chunkData, MAX_CHUNK_SIZE);

        MinecraftTypes.writeVarInt(out, this.blockEntities.length);
        for (BlockEntityInfo blockEntity : this.blockEntities) {
            out.writeByte(((blockEntity.getX() & 15) << 4) | blockEntity.getZ() & 15);
            out.writeShort(blockEntity.getY());
            MinecraftTypes.writeBlockEntityType(out, blockEntity.getType());
            MinecraftTypes.writeAnyTag(out, blockEntity.getNbt());
        }

        MinecraftTypes.writeLightUpdateData(out, this.lightData);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
