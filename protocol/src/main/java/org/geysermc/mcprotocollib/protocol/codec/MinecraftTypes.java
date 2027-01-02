package org.geysermc.mcprotocollib.protocol.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.cloudburstmc.math.imaginary.Quaternionf;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.TextureModel;
import org.geysermc.mcprotocollib.protocol.data.DefaultComponentSerializer;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatType;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatTypeDecoration;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.BlankFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.FixedFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.NumberFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.StyledFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.BitStorage;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.ChunkSection;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.GlobalPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.ListPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.MapPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.Palette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.PaletteType;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.palette.SingletonPalette;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugBeeInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugBrainDump;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugBreezeInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugEntityBlockIntersection;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugGameEventInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugGameEventListenerInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugGoalInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugHiveInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugNeighborUpdateInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugOrientationInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugPathInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugPoiInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugRaidsInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugStructuresInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugSubscriptions;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DebugVillageSectionsInfo;
import org.geysermc.mcprotocollib.protocol.data.game.debug.DedicatedServerTickTimeInfo;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EntityEvent;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EntityEventType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.UnknownEntityEvent;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.ModifierOperation;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.ArmadilloState;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.CopperGolemState;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.GlobalPos;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.HumanoidArm;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataTypes;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.PaintingVariant;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.SnifferState;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.VillagerData;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.WeatheringCopperState;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.BlockBreakStage;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.PlayerSpawnInfo;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.VillagerTrade;
import org.geysermc.mcprotocollib.protocol.data.game.item.HashedStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponent;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ResolvableFloat;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ResolvableInt;
import org.geysermc.mcprotocollib.protocol.data.game.level.LightUpdateData;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.TestInstanceBlockEntity;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.LevelEvent;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.LevelEventType;
import org.geysermc.mcprotocollib.protocol.data.game.level.event.UnknownLevelEvent;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.BlockParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.BubbleColumnUpParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ColorParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.DustColorTransitionParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.DustParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.GeyserBaseParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.GeyserParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ItemParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.Particle;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ParticleType;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.PowerParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.SculkChargeParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ShriekParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.SpellParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.TrailParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.VibrationParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.WaterCurrentDownParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.positionsource.BlockPositionSource;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.positionsource.EntityPositionSource;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.positionsource.PositionSource;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.positionsource.PositionSourceType;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.BuiltinSound;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.CustomSound;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.Sound;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.SoundCategory;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.Ingredient;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.FurnaceRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.RecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.RecipeDisplayType;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.ShapedCraftingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.ShapelessCraftingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.SmithingRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.StonecutterRecipeDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.AnyFuelSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.CompositeSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.DyedSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.EmptySlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemStackSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.OnlyWithComponentSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.RecipeSlotType;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SmithingTrimDemoSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.TagSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.WithAnyPotionSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.WithRemainderSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.StatisticCategory;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class MinecraftTypes {
    private static final int POSITION_X_SIZE = 38;
    private static final int POSITION_Y_SIZE = 12;
    private static final int POSITION_Z_SIZE = 38;
    private static final int POSITION_Y_SHIFT = 0xFFF;
    private static final int POSITION_WRITE_SHIFT = 0x3FFFFFF;

    public static void writeVarInt(ByteBuf buf, int value) {
        while ((value & ~0x7F) != 0) {
            buf.writeByte(value & 0x7F | 0x80);
            value >>>= 7;
        }

        buf.writeByte(value);
    }

    public static int readVarInt(ByteBuf buf) {
        int value = 0;
        int size = 0;

        byte b;
        do {
            if (size >= 35) {
                throw new RuntimeException("VarInt wider than 5 bytes");
            }
            b = buf.readByte();
            value |= (b & 0x7F) << size;
            size += 7;
        } while ((b & 0x80) == 0x80);

        return value;
    }

    public static void writeVarLong(ByteBuf buf, long value) {
        while ((value & ~0x7FL) != 0) {
            buf.writeByte((int) (value & 0x7F | 0x80));
            value >>>= 7;
        }

        buf.writeByte((int) value);
    }

    public static long readVarLong(ByteBuf buf) {
        long value = 0;
        int size = 0;

        byte b;
        do {
            if (size >= 70) {
                throw new RuntimeException("VarLong wider than 10 bytes");
            }
            b = buf.readByte();
            value |= (b & 0x7FL) << size;
            size += 7;
        } while ((b & 0x80) == 0x80);

        return value;
    }

    public static String readString(ByteBuf buf) {
        return MinecraftTypes.readString(buf, Short.MAX_VALUE);
    }

    public static String readString(ByteBuf buf, int maxLength) {
        int length = MinecraftTypes.readVarInt(buf);
        if (length > maxLength * 3) {
            throw new IllegalArgumentException("String buffer is longer than maximum allowed length");
        }
        String string = (String) buf.readCharSequence(length, StandardCharsets.UTF_8);
        if (string.length() > maxLength) {
            throw new IllegalArgumentException("String is longer than maximum allowed length");
        }

        return string;
    }

    public static void writeString(ByteBuf buf, String value) {
        MinecraftTypes.writeVarInt(buf, ByteBufUtil.utf8Bytes(value));
        buf.writeCharSequence(value, StandardCharsets.UTF_8);
    }

    public static <T> @Nullable T readNullable(ByteBuf buf, Function<ByteBuf, T> ifPresent) {
        if (buf.readBoolean()) {
            return ifPresent.apply(buf);
        } else {
            return null;
        }
    }

    public static <T> void writeNullable(ByteBuf buf, @Nullable T value, BiConsumer<ByteBuf, T> ifPresent) {
        if (value != null) {
            buf.writeBoolean(true);
            ifPresent.accept(buf, value);
        } else {
            buf.writeBoolean(false);
        }
    }

    public static <T> List<T> readList(ByteBuf buf, Function<ByteBuf, T> reader) {
        return readList(buf, reader, true);
    }

    public static <T> List<T> readList(ByteBuf buf, Function<ByteBuf, T> reader, boolean isNew) {
        int size = MinecraftTypes.readVarInt(buf);
        List<T> list;
        if (isNew) {
            list = new ArrayList<>(Math.min(size, 65536));
        } else {
            list = new ArrayList<>(size);
        }

        for (int i = 0; i < size; i++) {
            list.add(reader.apply(buf));
        }

        return list;
    }

    public static <T> void writeList(ByteBuf buf, List<T> value, BiConsumer<ByteBuf, T> writer) {
        MinecraftTypes.writeVarInt(buf, value.size());
        for (T t : value) {
            writer.accept(buf, t);
        }
    }

    public static <T extends @Nullable Object> T readLengthPrefixed(ByteBuf buf, int maxLength, Function<ByteBuf, T> reader) {
        int length = MinecraftTypes.readVarInt(buf);
        if (length < 0 || length > maxLength || length > buf.readableBytes()) {
            throw new IllegalArgumentException("Buffer is longer than maximum allowed length");
        } else {
            return reader.apply(buf.readSlice(length));
        }
    }

    public static int readCount(ByteBuf buf, int minimumBytesPerElement) {
        if (minimumBytesPerElement <= 0) {
            throw new IllegalArgumentException("Minimum element size must be positive");
        }
        int count = MinecraftTypes.readVarInt(buf);
        if (count < 0 || count > buf.readableBytes() / minimumBytesPerElement) {
            throw new IllegalArgumentException("Array size exceeds available input: " + count);
        }
        return count;
    }

    public static <T extends @Nullable Object> void writeLengthPrefixed(ByteBuf buf, int maxLength, T value, BiConsumer<ByteBuf, T> writer) {
        ByteBuf buf2 = Unpooled.buffer();

        try {
            writer.accept(buf2, value);
            int length = buf2.readableBytes();
            if (length > maxLength) {
                throw new IllegalArgumentException("Buffer is longer than maximum allowed length");
            }

            MinecraftTypes.writeVarInt(buf, length);
            buf.writeBytes(buf2);
        } finally {
            buf2.release();
        }
    }

    public static <T> Holder<T> readHolder(ByteBuf buf, Function<ByteBuf, T> readCustom) {
        int registryId = MinecraftTypes.readVarInt(buf);
        return registryId == 0 ? Holder.ofCustom(readCustom.apply(buf)) : Holder.ofId(registryId - 1);
    }

    public static <T> void writeHolder(ByteBuf buf, Holder<T> holder, BiConsumer<ByteBuf, T> writeCustom) {
        if (holder.isCustom()) {
            MinecraftTypes.writeVarInt(buf, 0);
            writeCustom.accept(buf, holder.custom());
        } else {
            MinecraftTypes.writeVarInt(buf, holder.id() + 1);
        }
    }

    public static HolderSet readHolderSet(ByteBuf buf) {
        int length = MinecraftTypes.readVarInt(buf) - 1;
        if (length == -1) {
            return new HolderSet(MinecraftTypes.readResourceLocation(buf));
        } else {
            IntList holders = new IntArrayList(Math.min(length, 65536));
            for (int i = 0; i < length; i++) {
                holders.add(MinecraftTypes.readVarInt(buf));
            }

            return new HolderSet(holders);
        }
    }

    public static void writeHolderSet(ByteBuf buf, HolderSet holderSet) {
        if (holderSet.getLocation() != null) {
            MinecraftTypes.writeVarInt(buf, 0);
            MinecraftTypes.writeResourceLocation(buf, holderSet.getLocation());
        } else {
            assert holderSet.getHolders() != null;
            MinecraftTypes.writeVarInt(buf, holderSet.getHolders().size() + 1);
            for (int holder : holderSet.getHolders()) {
                MinecraftTypes.writeVarInt(buf, holder);
            }
        }
    }

    @SuppressWarnings("PatternValidation")
    public static Key readResourceLocation(ByteBuf buf) {
        return Key.key(MinecraftTypes.readString(buf));
    }

    public static void writeResourceLocation(ByteBuf buf, Key location) {
        MinecraftTypes.writeString(buf, location.asString());
    }

    public static UUID readUUID(ByteBuf buf) {
        return new UUID(buf.readLong(), buf.readLong());
    }

    public static void writeUUID(ByteBuf buf, UUID uuid) {
        buf.writeLong(uuid.getMostSignificantBits());
        buf.writeLong(uuid.getLeastSignificantBits());
    }

    public static PublicKey readX509RSAPublicKey(ByteBuf buf) {
        return readX509PublicKey(buf, "RSA", 256);
    }

    public static void writeX509RSAPublicKey(ByteBuf buf, PublicKey key) {
        writeX509PublicKey(buf, key, "RSA", 256);
    }

    public static PublicKey readX509XDHPublicKey(ByteBuf buf) {
        return readX509PublicKey(buf, "XDH", 128);
    }

    public static void writeX509XDHPublicKey(ByteBuf buf, PublicKey key) {
        writeX509PublicKey(buf, key, "XDH", 128);
    }

    private static PublicKey readX509PublicKey(ByteBuf buf, String algorithm, int maxKeySize) {
        byte[] bytes = MinecraftTypes.readByteArray(buf, 256 + maxKeySize);

        try {
            return KeyFactory.getInstance(algorithm).generatePublic(new X509EncodedKeySpec(bytes));
        } catch (Exception e) {
            throw new IllegalStateException("Malformed public " + algorithm + " key bytes", e);
        }
    }

    private static void writeX509PublicKey(ByteBuf buf, PublicKey key, String algorithm, int maxKeySize) {
        String actualAlgorithm = key.getAlgorithm();
        if (!actualAlgorithm.equals(algorithm)) {
            throw new IllegalArgumentException("Expected " + algorithm + " key, but got " + actualAlgorithm);
        } else {
            String actualFormat = key.getFormat();
            if (!actualFormat.equals("X.509")) {
                throw new IllegalArgumentException("Expected X.509-encoded key, but got " + actualFormat);
            } else {
                MinecraftTypes.writeByteArray(buf, key.getEncoded(), 256 + maxKeySize);
            }
        }
    }

    public static byte[] readByteArray(ByteBuf buf) {
        return MinecraftTypes.readByteArray(buf, MinecraftTypes::readVarInt);
    }

    public static byte[] readByteArray(ByteBuf buf, int maxLength) {
        return MinecraftTypes.readByteArray(buf, bufx -> {
            int length = MinecraftTypes.readVarInt(bufx);
            if (length > maxLength) {
                throw new IllegalArgumentException("ByteArray with size " + length + " is bigger than allowed " + maxLength);
            } else {
                return length;
            }
        });
    }

    public static byte[] readByteArray(ByteBuf buf, ToIntFunction<ByteBuf> reader) {
        int length = reader.applyAsInt(buf);
        return MinecraftTypes.readFixedSizeByteArray(buf, length);
    }

    public static byte[] readFixedSizeByteArray(ByteBuf buf, int length) {
        if (length < 0 || length > buf.readableBytes()) {
            throw new IllegalArgumentException("Byte array size exceeds available input: " + length);
        }
        byte[] bytes = new byte[length];
        buf.readBytes(bytes);
        return bytes;
    }

    public static void writeByteArray(ByteBuf buf, byte[] bytes) {
        MinecraftTypes.writeByteArray(buf, bytes, MinecraftTypes::writeVarInt);
    }

    public static void writeByteArray(ByteBuf buf, byte[] bytes, int maxLength) {
        MinecraftTypes.writeByteArray(buf, bytes, (bufx, length) -> {
            if (bytes.length > maxLength) {
                throw new IllegalArgumentException("ByteArray with size " + length + " is bigger than allowed " + maxLength);
            }

            MinecraftTypes.writeVarInt(bufx, length);
        });
    }

    public static void writeByteArray(ByteBuf buf, byte[] bytes, ObjIntConsumer<ByteBuf> writer) {
        writer.accept(buf, bytes.length);
        MinecraftTypes.writeFixedSizeByteArray(buf, bytes, bytes.length);
    }

    public static void writeFixedSizeByteArray(ByteBuf buf, byte[] bytes, int length) {
        if (bytes.length != length) {
            throw new IllegalArgumentException("Invalid array size, expected " + length + ", but got " + bytes.length);
        }

        buf.writeBytes(bytes);
    }

    public static long[] readLongArray(ByteBuf buf) {
        return MinecraftTypes.readLongArray(buf, MinecraftTypes::readVarInt);
    }

    public static long[] readLongArray(ByteBuf buf, ToIntFunction<ByteBuf> reader) {
        int length = reader.applyAsInt(buf);
        if (length < 0 || length > buf.readableBytes() / Long.BYTES) {
            throw new IllegalArgumentException("Long array size exceeds available input: " + length);
        }

        long[] l = new long[length];
        return readFixedSizeLongArray(buf, l);
    }

    public static long[] readFixedSizeLongArray(ByteBuf buf, long[] l) {
        for (int index = 0; index < l.length; index++) {
            l[index] = buf.readLong();
        }

        return l;
    }

    public static void writeLongArray(ByteBuf buf, long[] l) {
        MinecraftTypes.writeLongArray(buf, l, MinecraftTypes::writeVarInt);
    }

    public static void writeLongArray(ByteBuf buf, long[] l, ObjIntConsumer<ByteBuf> writer) {
        writer.accept(buf, l.length);
        MinecraftTypes.writeFixedSizeLongArray(buf, l);
    }

    public static void writeFixedSizeLongArray(ByteBuf buf, long[] l) {
        for (long value : l) {
            buf.writeLong(value);
        }
    }

    public static @Nullable NbtMap readCompoundTag(ByteBuf buf) {
        return readTag(buf, NbtType.COMPOUND);
    }

    public static NbtMap readCompoundTagOrThrow(ByteBuf buf) {
        NbtMap tag = readCompoundTag(buf);
        if (tag == null) {
            throw new IllegalStateException("Got end-tag when trying to read NbtMap");
        }
        return tag;
    }

    public static <T> T readTagOrThrow(ByteBuf buf, NbtType<T> expected) {
        T tag = readTag(buf, expected);
        if (tag == null) {
            throw new IllegalStateException("Got end-tag when trying to read " + expected.getTypeName());
        }
        return tag;
    }

    public static <T> @Nullable T readTag(ByteBuf buf, NbtType<T> expected) {
        Object tag = MinecraftTypes.readAnyTag(buf);

        if (tag == null) {
            return null;
        }

        Class<T> tagClass = expected.getTagClass();
        if (!tagClass.isInstance(tag)) {
            throw new IllegalStateException("Expected tag of type " + tagClass.getName() + " but got " + tag.getClass().getName());
        }

        return tagClass.cast(tag);
    }

    public static Object readAnyTagOrThrow(ByteBuf buf) {
        Object tag = readAnyTag(buf);
        if (tag == null) {
            throw new IllegalStateException("Got end-tag when trying to read any non-null tag");
        }
        return tag;
    }

    public static @Nullable Object readAnyTag(ByteBuf buf) {
        try {
            ByteBufInputStream input = new ByteBufInputStream(buf);

            int typeId = input.readUnsignedByte();
            if (typeId == 0) {
                return null;
            }

            NbtType<?> type = NbtType.byId(typeId);

            // Mojang's codecs, for untrusted sources, use a maximum size of 2048 KiB when reading: https://mcsrc.dev/2/26.2/net/minecraft/nbt/NbtAccounter#L6
            return new NBTInputStream(input, 2097152L).readValue(type, 512);
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
    }

    public static void writeAnyTag(ByteBuf buf, @Nullable Object tag) {
        try {
            ByteBufOutputStream output = new ByteBufOutputStream(buf);

            if (tag == null) {
                output.writeByte(0);
                return;
            }

            NbtType<?> type = NbtType.byClass(tag.getClass());
            output.writeByte(type.getId());

            new NBTOutputStream(output).writeValue(tag, 512);
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
    }

    public static @Nullable ItemStack readOptionalItemStack(ByteBuf buf) {
        return MinecraftTypes.readOptionalItemStack(buf, false);
    }

    public static void writeOptionalItemStack(ByteBuf buf, @Nullable ItemStack item) {
        MinecraftTypes.writeOptionalItemStack(buf, item, false);
    }

    public static @Nullable ItemStack readOptionalItemStack(ByteBuf buf, boolean untrusted) {
        int count = MinecraftTypes.readVarInt(buf);
        if (count <= 0) {
            return null;
        }

        int item = MinecraftTypes.readVarInt(buf);
        DataComponents components;
        try {
            components = MinecraftTypes.readDataComponentPatch(buf, untrusted);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Exception while reading components for item " + item, e);
        }
        return new ItemStack(item, count, components);
    }

    public static void writeOptionalItemStack(ByteBuf buf, @Nullable ItemStack item, boolean untrusted) {
        boolean empty = item == null || item.getAmount() <= 0;
        MinecraftTypes.writeVarInt(buf, !empty ? item.getAmount() : 0);
        if (!empty) {
            MinecraftTypes.writeVarInt(buf, item.getId());
            MinecraftTypes.writeDataComponentPatch(buf, item.getDataComponentsPatch(), untrusted);
        }
    }

    public static ItemStack readItemStack(ByteBuf buf) {
        return Objects.requireNonNull(MinecraftTypes.readOptionalItemStack(buf), "expected non-empty item stack");
    }

    public static void writeItemStack(ByteBuf buf, ItemStack item) {
        if (item.getAmount() <= 0) {
            throw new IllegalArgumentException("Expected non-empty item stack");
        }
        MinecraftTypes.writeOptionalItemStack(buf, item);
    }

    public static ItemStack readItemStackTemplate(ByteBuf buf) {
        int id = MinecraftTypes.readVarInt(buf);
        int count = MinecraftTypes.readVarInt(buf);
        DataComponents components = MinecraftTypes.readDataComponentPatch(buf, false);
        return new ItemStack(id, count, components);
    }

    public static void writeItemStackTemplate(ByteBuf buf, ItemStack template) {
        MinecraftTypes.writeVarInt(buf, template.getId());
        MinecraftTypes.writeVarInt(buf, template.getAmount());
        MinecraftTypes.writeDataComponentPatch(buf, template.getDataComponentsPatch(), false);
    }

    public static @Nullable DataComponents readDataComponentPatch(ByteBuf buf, boolean untrusted) {
        int nonNullComponents = MinecraftTypes.readVarInt(buf);
        int nullComponents = MinecraftTypes.readVarInt(buf);
        if (nonNullComponents == 0 && nullComponents == 0) {
            return null;
        }

        Map<DataComponentType<?>, DataComponent<?, ?>> dataComponents = new HashMap<>();
        if (untrusted) {
            for (int k = 0; k < nonNullComponents; k++) {
                DataComponentType<?> dataComponentType = DataComponentTypes.read(buf);
                DataComponent<?, ?> dataComponent = MinecraftTypes.readLengthPrefixed(buf, Integer.MAX_VALUE, dataComponentType::readDataComponent);
                dataComponents.put(dataComponentType, dataComponent);
            }
        } else {
            for (int k = 0; k < nonNullComponents; k++) {
                DataComponentType<?> dataComponentType = DataComponentTypes.read(buf);
                DataComponent<?, ?> dataComponent = dataComponentType.readDataComponent(buf);
                dataComponents.put(dataComponentType, dataComponent);
            }
        }

        for (int k = 0; k < nullComponents; k++) {
            DataComponentType<?> dataComponentType = DataComponentTypes.read(buf);
            DataComponent<?, ?> dataComponent = dataComponentType.readNullDataComponent();
            dataComponents.put(dataComponentType, dataComponent);
        }

        return new DataComponents(dataComponents);
    }

    public static void writeDataComponentPatch(ByteBuf buf, @Nullable DataComponents dataComponents, boolean untrusted) {
        if (dataComponents == null) {
            MinecraftTypes.writeVarInt(buf, 0);
            MinecraftTypes.writeVarInt(buf, 0);
        } else {
            int i = 0;
            int j = 0;
            for (DataComponent<?, ?> component : dataComponents.getDataComponents().values()) {
                if (component.getValue() != null) {
                    i++;
                } else {
                    j++;
                }
            }

            MinecraftTypes.writeVarInt(buf, i);
            MinecraftTypes.writeVarInt(buf, j);

            if (untrusted) {
                for (DataComponent<?, ?> component : dataComponents.getDataComponents().values()) {
                    if (component.getValue() != null) {
                        MinecraftTypes.writeVarInt(buf, component.getType().getId());
                        MinecraftTypes.writeLengthPrefixed(buf, Integer.MAX_VALUE, component, (buf2, component2) -> component2.write(buf2));
                    }
                }
            } else {
                for (DataComponent<?, ?> component : dataComponents.getDataComponents().values()) {
                    if (component.getValue() != null) {
                        MinecraftTypes.writeVarInt(buf, component.getType().getId());
                        component.write(buf);
                    }
                }
            }

            for (DataComponent<?, ?> component : dataComponents.getDataComponents().values()) {
                if (component.getValue() == null) {
                    MinecraftTypes.writeVarInt(buf, component.getType().getId());
                }
            }
        }
    }

    public static HashedStack readHashedStack(ByteBuf buf) {
        int id = MinecraftTypes.readVarInt(buf);
        int count = MinecraftTypes.readVarInt(buf);

        Map<DataComponentType<?>, Integer> addedComponents = new HashMap<>();
        int length = MinecraftTypes.readVarInt(buf);
        for (int i = 0; i < length; i++) {
            addedComponents.put(DataComponentTypes.from(MinecraftTypes.readVarInt(buf)), buf.readInt());
        }

        Set<DataComponentType<?>> removedComponents = new HashSet<>();
        length = MinecraftTypes.readVarInt(buf);
        for (int i = 0; i < length; i++) {
            removedComponents.add(DataComponentTypes.from(MinecraftTypes.readVarInt(buf)));
        }

        return new HashedStack(id, count, addedComponents, removedComponents);
    }

    public static void writeHashedStack(ByteBuf buf, HashedStack hashedStack) {
        MinecraftTypes.writeVarInt(buf, hashedStack.id());
        MinecraftTypes.writeVarInt(buf, hashedStack.count());

        MinecraftTypes.writeVarInt(buf, hashedStack.addedComponents().size());
        for (Map.Entry<DataComponentType<?>, Integer> entry : hashedStack.addedComponents().entrySet()) {
            MinecraftTypes.writeVarInt(buf, entry.getKey().getId());
            buf.writeInt(entry.getValue());
        }

        MinecraftTypes.writeVarInt(buf, hashedStack.removedComponents().size());
        for (DataComponentType<?> entry : hashedStack.removedComponents()) {
            MinecraftTypes.writeVarInt(buf, entry.getId());
        }
    }

    public static VillagerTrade.ItemCost readItemCost(ByteBuf buf) {
        int item = MinecraftTypes.readVarInt(buf);
        int count = MinecraftTypes.readVarInt(buf);
        return new VillagerTrade.ItemCost(item, count, MinecraftTypes.readExactComponentMatcher(buf));
    }

    public static void writeItemCost(ByteBuf buf, VillagerTrade.ItemCost itemCost) {
        MinecraftTypes.writeVarInt(buf, itemCost.itemId());
        MinecraftTypes.writeVarInt(buf, itemCost.count());
        MinecraftTypes.writeExactComponentMatcher(buf, itemCost.components());
    }

    public static Map<DataComponentType<?>, DataComponent<?, ?>> readExactComponentMatcher(ByteBuf buf) {
        Map<DataComponentType<?>, DataComponent<?, ?>> dataComponents = new HashMap<>();
        int length = MinecraftTypes.readVarInt(buf);
        for (int i = 0; i < length; i++) {
            DataComponentType<?> type = DataComponentTypes.from(MinecraftTypes.readVarInt(buf));
            dataComponents.put(type, type.readDataComponent(buf));
        }
        return dataComponents;
    }

    public static void writeExactComponentMatcher(ByteBuf buf, Map<DataComponentType<?>, DataComponent<?, ?>> dataComponents) {
        MinecraftTypes.writeVarInt(buf, dataComponents.size());
        for (Map.Entry<DataComponentType<?>, DataComponent<?, ?>> entry : dataComponents.entrySet()) {
            MinecraftTypes.writeVarInt(buf, entry.getKey().getId());
            entry.getValue().write(buf);
        }
    }

    public static TestInstanceBlockEntity readTestBlockEntity(ByteBuf buf) {
        Key test = MinecraftTypes.readNullable(buf, MinecraftTypes::readResourceLocation);
        Vector3i size = MinecraftTypes.readVec3i(buf);
        int rotation = MinecraftTypes.readVarInt(buf);
        boolean ignoreEntities = buf.readBoolean();
        int status = MinecraftTypes.readVarInt(buf);
        Component errorMessage = MinecraftTypes.readNullable(buf, MinecraftTypes::readComponent);
        return new TestInstanceBlockEntity(test, size, rotation, ignoreEntities, status, errorMessage);
    }

    public static void writeTestBlockEntity(ByteBuf buf, TestInstanceBlockEntity testBlockEntity) {
        MinecraftTypes.writeNullable(buf, testBlockEntity.test(), MinecraftTypes::writeResourceLocation);
        MinecraftTypes.writeVec3i(buf, testBlockEntity.size());
        MinecraftTypes.writeVarInt(buf, testBlockEntity.rotation());
        buf.writeBoolean(testBlockEntity.ignoreEntities());
        MinecraftTypes.writeVarInt(buf, testBlockEntity.status());
        MinecraftTypes.writeNullable(buf, testBlockEntity.errorMessage(), MinecraftTypes::writeComponent);
    }

    public static Vector3i readVec3i(ByteBuf buf) {
        int x = MinecraftTypes.readVarInt(buf);
        int y = MinecraftTypes.readVarInt(buf);
        int z = MinecraftTypes.readVarInt(buf);
        return Vector3i.from(x, y, z);
    }

    public static void writeVec3i(ByteBuf buf, Vector3i vec) {
        MinecraftTypes.writeVarInt(buf, vec.getX());
        MinecraftTypes.writeVarInt(buf, vec.getY());
        MinecraftTypes.writeVarInt(buf, vec.getZ());
    }

    public static Vector3d readLpVec3(ByteBuf buf) {
        int first = buf.readUnsignedByte();
        if (first == 0) {
            return Vector3d.ZERO;
        }

        int second = buf.readUnsignedByte();
        long third = buf.readUnsignedInt();
        long packed = third << 16 | second << 8 | first;
        long magicMultiplier = first & 3;
        if ((first & 4) == 4) {
            magicMultiplier |= (MinecraftTypes.readVarInt(buf) & 0xFFFFFFFFL) << 2;
        }

        return Vector3d.from(
            unpackLpVec3Component(packed >> 3) * magicMultiplier,
            unpackLpVec3Component(packed >> 18) * magicMultiplier,
            unpackLpVec3Component(packed >> 33) * magicMultiplier
        );
    }

    private static double unpackLpVec3Component(long packed) {
        return Math.min(packed & 32767L, 32766.0) * 2.0 / 32766.0 - 1.0;
    }

    public static void writeLpVec3(ByteBuf buf, Vector3d vec) {
        double sanitizedX = sanitizeLpVec3Component(vec.getX());
        double sanitizedY = sanitizeLpVec3Component(vec.getY());
        double sanitizedZ = sanitizeLpVec3Component(vec.getZ());
        double maxVal = Math.max(Math.abs(sanitizedX), Math.max(Math.abs(sanitizedY), Math.abs(sanitizedZ)));
        if (maxVal < 3.051944088384301E-5) {
            buf.writeByte(0);
            return;
        }
        long scale = (long) Math.ceil(maxVal);
        boolean scaleTooLargeForBits = (scale & 3L) != scale;
        long scaleBits = scaleTooLargeForBits ? scale & 3L | 4L : scale;
        long encodedX = packLpVec3Component(sanitizedX / scale) << 3;
        long encodedY = packLpVec3Component(sanitizedY / scale) << 18;
        long encodedZ = packLpVec3Component(sanitizedZ / scale) << 33;
        long packed = scaleBits | encodedX | encodedY | encodedZ;
        buf.writeByte((byte) packed);
        buf.writeByte((byte) (packed >> 8));
        buf.writeInt((int) (packed >> 16));
        if (scaleTooLargeForBits) {
            MinecraftTypes.writeVarInt(buf, (int) (scale >> 2));
        }
    }

    private static double sanitizeLpVec3Component(double d) {
        if (Double.isNaN(d)) {
            return 0.0;
        } else if (d < -1.7179869183E10) {
            return -1.7179869183E10;
        } else if (d > 1.7179869183E10) {
            return 1.7179869183E10;
        }
        return d;
    }

    private static long packLpVec3Component(double d) {
        return Math.round((d * 0.5 + 0.5) * 32766.0);
    }

    public static Vector3i readPosition(ByteBuf buf) {
        long val = buf.readLong();

        int x = (int) (val >> POSITION_X_SIZE);
        int y = (int) (val << 52 >> 52);
        int z = (int) (val << 26 >> POSITION_Z_SIZE);

        return Vector3i.from(x, y, z);
    }

    public static void writePosition(ByteBuf buf, Vector3i pos) {
        long x = pos.getX() & POSITION_WRITE_SHIFT;
        long y = pos.getY() & POSITION_Y_SHIFT;
        long z = pos.getZ() & POSITION_WRITE_SHIFT;

        buf.writeLong(x << POSITION_X_SIZE | z << POSITION_Y_SIZE | y);
    }

    public static double readMovementDelta(ByteBuf buf) {
        return buf.readShort() / 4096D;
    }

    public static void writeMovementDelta(ByteBuf buf, double delta) {
        long encoded = Math.round(delta * 4096);
        if (!Double.isFinite(delta) || encoded < Short.MIN_VALUE || encoded > Short.MAX_VALUE) {
            throw new IllegalArgumentException("Relative movement out of range: " + delta);
        }
        buf.writeShort((int) encoded);
    }

    public static Vector3f readRotation(ByteBuf buf) {
        float x = buf.readFloat();
        float y = buf.readFloat();
        float z = buf.readFloat();

        return Vector3f.from(x, y, z);
    }

    public static void writeRotation(ByteBuf buf, Vector3f rot) {
        buf.writeFloat(rot.getX());
        buf.writeFloat(rot.getY());
        buf.writeFloat(rot.getZ());
    }

    public static float readPackedDegrees(ByteBuf buf) {
        return buf.readByte() * 360F / 256F;
    }

    public static void writePackedDegrees(ByteBuf buf, float degrees) {
        buf.writeByte((int) Math.floor(degrees * 256F / 360F));
    }

    public static Quaternionf readQuaternion(ByteBuf buf) {
        float x = buf.readFloat();
        float y = buf.readFloat();
        float z = buf.readFloat();
        float w = buf.readFloat();

        return Quaternionf.from(x, y, z, w);
    }

    public static void writeQuaternion(ByteBuf buf, Quaternionf vec4) {
        buf.writeFloat(vec4.getX());
        buf.writeFloat(vec4.getY());
        buf.writeFloat(vec4.getZ());
        buf.writeFloat(vec4.getW());
    }

    public static Direction readDirection(ByteBuf buf) {
        return Direction.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeDirection(ByteBuf buf, Direction dir) {
        MinecraftTypes.writeEnum(buf, dir);
    }

    public static Pose readPose(ByteBuf buf) {
        return Pose.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writePose(ByteBuf buf, Pose pose) {
        MinecraftTypes.writeEnum(buf, pose);
    }

    public static Holder<PaintingVariant> readPaintingVariant(ByteBuf buf) {
        return MinecraftTypes.readHolder(buf, input -> {
            return new PaintingVariant(MinecraftTypes.readVarInt(input), MinecraftTypes.readVarInt(input), MinecraftTypes.readResourceLocation(input),
                    MinecraftTypes.readNullable(input, MinecraftTypes::readComponent), MinecraftTypes.readNullable(input, MinecraftTypes::readComponent));
        });
    }

    public static void writePaintingVariant(ByteBuf buf, Holder<PaintingVariant> variantHolder) {
        MinecraftTypes.writeHolder(buf, variantHolder, (output, variant) -> {
            MinecraftTypes.writeVarInt(buf, variant.width());
            MinecraftTypes.writeVarInt(buf, variant.height());
            MinecraftTypes.writeResourceLocation(buf, variant.assetId());
            MinecraftTypes.writeNullable(buf, variant.title(), MinecraftTypes::writeComponent);
            MinecraftTypes.writeNullable(buf, variant.author(), MinecraftTypes::writeComponent);
        });
    }

    public static SnifferState readSnifferState(ByteBuf buf) {
        return SnifferState.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeSnifferState(ByteBuf buf, SnifferState state) {
        MinecraftTypes.writeEnum(buf, state);
    }

    public static ArmadilloState readArmadilloState(ByteBuf buf) {
        return ArmadilloState.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeArmadilloState(ByteBuf buf, ArmadilloState state) {
        MinecraftTypes.writeEnum(buf, state);
    }

    public static CopperGolemState readCopperGolemState(ByteBuf buf) {
        return CopperGolemState.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeCopperGolemState(ByteBuf buf, CopperGolemState state) {
        MinecraftTypes.writeEnum(buf, state);
    }

    public static WeatheringCopperState readWeatheringCopperState(ByteBuf buf) {
        return WeatheringCopperState.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeWeatheringCopperState(ByteBuf buf, WeatheringCopperState state) {
        MinecraftTypes.writeEnum(buf, state);
    }

    public static HumanoidArm readHumanoidArm(ByteBuf buf) {
        return HumanoidArm.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeHumanoidArm(ByteBuf buf, HumanoidArm arm) {
        MinecraftTypes.writeVarInt(buf, arm.ordinal());
    }

    private static void writeEnum(ByteBuf buf, Enum<?> e) {
        MinecraftTypes.writeVarInt(buf, e.ordinal());
    }

    public static Component readComponent(ByteBuf buf) {
        // do not use NbtMap, as mojang serializes a plaintext component as just a single StringTag, and technically 3rd-party servers could send lists
        Object tag = readAnyTag(buf);
        if (tag == null) {
            throw new IllegalArgumentException("Got end-tag when trying to read Component");
        }
        return DefaultComponentSerializer.nbt().deserialize(tag);
    }

    public static void writeComponent(ByteBuf buf, Component component) {
        writeAnyTag(buf, DefaultComponentSerializer.nbt().serialize(component));
    }

    public static EntityMetadata<?, ?>[] readEntityMetadata(ByteBuf buf) {
        List<EntityMetadata<?, ?>> ret = new ArrayList<>();
        int id;
        while ((id = buf.readUnsignedByte()) != 255) {
            ret.add(MinecraftTypes.readMetadata(buf, id));
        }

        return ret.toArray(new EntityMetadata<?, ?>[0]);
    }

    public static void writeEntityMetadata(ByteBuf buf, EntityMetadata<?, ?>[] metadata) {
        for (EntityMetadata<?, ?> meta : metadata) {
            MinecraftTypes.writeMetadata(buf, meta);
        }

        buf.writeByte(255);
    }

    public static EntityMetadata<?, ?> readMetadata(ByteBuf buf, int id) {
        MetadataType<?> type = MinecraftTypes.readMetadataType(buf);
        return type.readMetadata(buf, id);
    }

    public static void writeMetadata(ByteBuf buf, EntityMetadata<?, ?> metadata) {
        buf.writeByte(metadata.getId());
        MinecraftTypes.writeMetadataType(buf, metadata.getType());
        metadata.write(buf);
    }

    public static MetadataType<?> readMetadataType(ByteBuf buf) {
        int id = MinecraftTypes.readVarInt(buf);
        if (id >= MetadataTypes.size()) {
            throw new IllegalArgumentException("Received id " + id + " for MetadataType when the maximum was " + MetadataTypes.size() + "!");
        }

        return MetadataTypes.from(id);
    }

    public static void writeMetadataType(ByteBuf buf, MetadataType<?> type) {
        MinecraftTypes.writeVarInt(buf, type.getId());
    }

    public static GlobalPos readGlobalPos(ByteBuf buf) {
        Key dimension = readResourceLocation(buf);
        Vector3i pos = MinecraftTypes.readPosition(buf);
        return new GlobalPos(dimension, pos);
    }

    public static void writeGlobalPos(ByteBuf buf, GlobalPos pos) {
        MinecraftTypes.writeResourceLocation(buf, pos.getDimension());
        MinecraftTypes.writePosition(buf, pos.getPosition());
    }

    public static PlayerSpawnInfo readPlayerSpawnInfo(ByteBuf buf) {
        int dimension = MinecraftTypes.readVarInt(buf);
        Key worldName = MinecraftTypes.readResourceLocation(buf);
        GameMode gameMode = GameMode.byId(buf.readByte());
        GameMode previousGamemode = GameMode.byNullableId(buf.readByte());
        boolean flat = buf.readBoolean();
        GlobalPos lastDeathPos = MinecraftTypes.readNullable(buf, MinecraftTypes::readGlobalPos);
        int portalCooldown = MinecraftTypes.readVarInt(buf);
        int seaLevel = MinecraftTypes.readVarInt(buf);
        return new PlayerSpawnInfo(dimension, worldName, gameMode, previousGamemode, flat, lastDeathPos, portalCooldown, seaLevel);
    }

    public static void writePlayerSpawnInfo(ByteBuf buf, PlayerSpawnInfo info) {
        MinecraftTypes.writeVarInt(buf, info.getDimension());
        MinecraftTypes.writeResourceLocation(buf, info.getWorldName());
        buf.writeByte(info.getGameMode().ordinal());
        buf.writeByte(GameMode.toNullableId(info.getPreviousGamemode()));
        buf.writeBoolean(info.isFlat());
        MinecraftTypes.writeNullable(buf, info.getLastDeathPos(), MinecraftTypes::writeGlobalPos);
        MinecraftTypes.writeVarInt(buf, info.getPortalCooldown());
        MinecraftTypes.writeVarInt(buf, info.getSeaLevel());
    }

    public static ParticleType readParticleType(ByteBuf buf) {
        int id = MinecraftTypes.readVarInt(buf);
        return Objects.requireNonNull(ParticleType.from(id), "Received invalid particle type: " + id);
    }

    public static void writeParticleType(ByteBuf buf, ParticleType type) {
        MinecraftTypes.writeEnum(buf, type);
    }

    public static Particle readParticle(ByteBuf buf) {
        ParticleType particleType = MinecraftTypes.readParticleType(buf);
        return new Particle(particleType, MinecraftTypes.readParticleData(buf, particleType));
    }

    public static void writeParticle(ByteBuf buf, Particle particle) {
        MinecraftTypes.writeEnum(buf, particle.getType());
        MinecraftTypes.writeParticleData(buf, particle.getType(), particle.getData());
    }

    public static @Nullable ParticleData readParticleData(ByteBuf buf, ParticleType type) {
        return switch (type) {
            case BLOCK, BLOCK_MARKER, FALLING_DUST, DUST_PILLAR, BLOCK_CRUMBLE -> new BlockParticleData(MinecraftTypes.readVarInt(buf));
            case GEYSER, GEYSER_PLUME -> new GeyserParticleData(buf.readInt());
            case GEYSER_BASE, GEYSER_POOF -> new GeyserBaseParticleData(buf.readInt(), buf.readFloat());
            case DRAGON_BREATH -> new PowerParticleData(buf.readFloat());
            case DUST -> {
                int color = buf.readInt();
                float scale = buf.readFloat();
                yield new DustParticleData(color, scale);
            }
            case DUST_COLOR_TRANSITION -> {
                int color = buf.readInt();
                int newColor = buf.readInt();
                float scale = buf.readFloat();
                yield new DustColorTransitionParticleData(color, scale, newColor);
            }
            case EFFECT, INSTANT_EFFECT -> {
                int color = buf.readInt();
                float power = buf.readFloat();
                yield new SpellParticleData(color, power);
            }
            case ENTITY_EFFECT, TINTED_LEAVES, FLASH -> new ColorParticleData(buf.readInt());
            case ITEM -> new ItemParticleData(MinecraftTypes.readItemStackTemplate(buf));
            case SCULK_CHARGE -> new SculkChargeParticleData(buf.readFloat());
            case SHRIEK -> new ShriekParticleData(MinecraftTypes.readVarInt(buf));
            case TRAIL -> new TrailParticleData(Vector3d.from(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readInt(), MinecraftTypes.readVarInt(buf));
            case VIBRATION -> new VibrationParticleData(MinecraftTypes.readPositionSource(buf), MinecraftTypes.readVarInt(buf));
            case CURRENT_DOWN -> new WaterCurrentDownParticleData(buf.readFloat());
            case BUBBLE_COLUMN_UP -> new BubbleColumnUpParticleData(buf.readFloat());
            default -> null;
        };
    }

    public static void writeParticleData(ByteBuf buf, ParticleType type, @Nullable ParticleData data) {
        switch (type) {
            case GEYSER, GEYSER_PLUME -> buf.writeInt(((GeyserParticleData) Objects.requireNonNull(data)).waterBlocks());
            case GEYSER_BASE, GEYSER_POOF -> {
                GeyserBaseParticleData geyser = (GeyserBaseParticleData) Objects.requireNonNull(data);
                buf.writeInt(geyser.waterBlocks());
                buf.writeFloat(geyser.burstImpulseBase());
            }
            case DRAGON_BREATH -> buf.writeFloat(((PowerParticleData) Objects.requireNonNull(data)).getPower());
            case EFFECT, INSTANT_EFFECT -> {
                SpellParticleData spell = (SpellParticleData) Objects.requireNonNull(data);
                buf.writeInt(spell.getColor());
                buf.writeFloat(spell.getPower());
            }
            case BLOCK, BLOCK_MARKER, FALLING_DUST, DUST_PILLAR, BLOCK_CRUMBLE -> {
                BlockParticleData blockData = (BlockParticleData) Objects.requireNonNull(data);
                MinecraftTypes.writeVarInt(buf, blockData.getBlockState());
            }
            case DUST -> {
                DustParticleData dustData = (DustParticleData) Objects.requireNonNull(data);
                buf.writeInt(dustData.getColor());
                buf.writeFloat(dustData.getScale());
            }
            case DUST_COLOR_TRANSITION -> {
                DustColorTransitionParticleData dustData = (DustColorTransitionParticleData) Objects.requireNonNull(data);
                buf.writeInt(dustData.getColor());
                buf.writeInt(dustData.getNewColor());
                buf.writeFloat(dustData.getScale());
            }
            case ENTITY_EFFECT, TINTED_LEAVES, FLASH -> {
                ColorParticleData entityEffectData = (ColorParticleData) Objects.requireNonNull(data);
                buf.writeInt(entityEffectData.getColor());
            }
            case ITEM -> {
                ItemParticleData itemData = (ItemParticleData) Objects.requireNonNull(data);
                MinecraftTypes.writeItemStackTemplate(buf, itemData.getItemStack());
            }
            case SCULK_CHARGE -> {
                SculkChargeParticleData sculkData = (SculkChargeParticleData) Objects.requireNonNull(data);
                buf.writeFloat(sculkData.getRoll());
            }
            case SHRIEK -> {
                ShriekParticleData shriekData = (ShriekParticleData) Objects.requireNonNull(data);
                MinecraftTypes.writeVarInt(buf, shriekData.getDelay());
            }
            case TRAIL -> {
                TrailParticleData trailData = (TrailParticleData) Objects.requireNonNull(data);
                buf.writeDouble(trailData.target().getX());
                buf.writeDouble(trailData.target().getY());
                buf.writeDouble(trailData.target().getZ());
                buf.writeInt(trailData.color());
                MinecraftTypes.writeVarInt(buf, trailData.duration());
            }
            case VIBRATION -> {
                VibrationParticleData vibrationData = (VibrationParticleData) Objects.requireNonNull(data);
                MinecraftTypes.writePositionSource(buf, vibrationData.getPositionSource());
                MinecraftTypes.writeVarInt(buf, vibrationData.getArrivalTicks());
            }
            case CURRENT_DOWN -> {
                WaterCurrentDownParticleData currentDownData = (WaterCurrentDownParticleData) Objects.requireNonNull(data);
                buf.writeFloat(currentDownData.radius());
            }
            case BUBBLE_COLUMN_UP -> {
                BubbleColumnUpParticleData bubbleColumnUpData = (BubbleColumnUpParticleData) Objects.requireNonNull(data);
                buf.writeFloat(bubbleColumnUpData.popChance());
            }
        }
    }

    public static NumberFormat readNumberFormat(ByteBuf buf) {
        int id = MinecraftTypes.readVarInt(buf);
        return switch (id) {
            case 0 -> BlankFormat.INSTANCE;
            case 1 -> new StyledFormat(MinecraftTypes.readCompoundTagOrThrow(buf));
            case 2 -> new FixedFormat(MinecraftTypes.readComponent(buf));
            default -> throw new IllegalArgumentException("Unknown number format type: " + id);
        };
    }

    public static void writeNumberFormat(ByteBuf buf, NumberFormat numberFormat) {
        if (numberFormat instanceof BlankFormat) {
            MinecraftTypes.writeVarInt(buf, 0);
        } else if (numberFormat instanceof StyledFormat styledFormat) {
            MinecraftTypes.writeVarInt(buf, 1);
            MinecraftTypes.writeAnyTag(buf, styledFormat.getStyle());
        } else if (numberFormat instanceof FixedFormat fixedFormat) {
            MinecraftTypes.writeVarInt(buf, 2);
            MinecraftTypes.writeComponent(buf, fixedFormat.getValue());
        } else {
            throw new IllegalArgumentException("Unknown number format: " + numberFormat);
        }
    }

    public static ChatType readChatType(ByteBuf buf) {
        return new ChatType(readChatTypeDecoration(buf), readChatTypeDecoration(buf));
    }

    public static void writeChatType(ByteBuf buf, ChatType chatType) {
        MinecraftTypes.writeChatTypeDecoration(buf, chatType.chat());
        MinecraftTypes.writeChatTypeDecoration(buf, chatType.narration());
    }

    public static ChatTypeDecoration readChatTypeDecoration(ByteBuf buf) {
        String translationKey = MinecraftTypes.readString(buf);

        int size = MinecraftTypes.readCount(buf, 1);
        List<ChatTypeDecoration.Parameter> parameters = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            parameters.add(ChatTypeDecoration.Parameter.fromId(MinecraftTypes.readVarInt(buf)));
        }

        NbtMap style = MinecraftTypes.readCompoundTagOrThrow(buf);
        return new ChatType.ChatTypeDecorationImpl(translationKey, parameters, style);
    }

    public static void writeChatTypeDecoration(ByteBuf buf, ChatTypeDecoration decoration) {
        MinecraftTypes.writeString(buf, decoration.translationKey());

        MinecraftTypes.writeVarInt(buf, decoration.parameters().size());
        for (ChatTypeDecoration.Parameter parameter : decoration.parameters()) {
            MinecraftTypes.writeVarInt(buf, parameter.getId());
        }

        MinecraftTypes.writeAnyTag(buf, decoration.style());
    }

    public static PositionSource readPositionSource(ByteBuf buf) {
        PositionSourceType type = PositionSourceType.from(MinecraftTypes.readVarInt(buf));
        return switch (type) {
            case BLOCK -> new BlockPositionSource(MinecraftTypes.readPosition(buf));
            case ENTITY -> new EntityPositionSource(MinecraftTypes.readVarInt(buf), buf.readFloat());
        };
    }

    public static void writePositionSource(ByteBuf buf, PositionSource positionSource) {
        MinecraftTypes.writeVarInt(buf, positionSource.getType().ordinal());
        if (positionSource instanceof BlockPositionSource blockPositionSource) {
            MinecraftTypes.writePosition(buf, blockPositionSource.getPosition());
        } else if (positionSource instanceof EntityPositionSource entityPositionSource) {
            MinecraftTypes.writeVarInt(buf, entityPositionSource.getEntityId());
            buf.writeFloat(entityPositionSource.getYOffset());
        } else {
            throw new IllegalStateException("Unknown position source type!");
        }
    }

    public static VillagerData readVillagerData(ByteBuf buf) {
        return new VillagerData(MinecraftTypes.readVarInt(buf), MinecraftTypes.readVarInt(buf), MinecraftTypes.readVarInt(buf));
    }

    public static void writeVillagerData(ByteBuf buf, VillagerData villagerData) {
        MinecraftTypes.writeVarInt(buf, villagerData.getType());
        MinecraftTypes.writeVarInt(buf, villagerData.getProfession());
        MinecraftTypes.writeVarInt(buf, villagerData.getLevel());
    }

    public static ModifierOperation readModifierOperation(ByteBuf buf) {
        return ModifierOperation.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeModifierOperation(ByteBuf buf, ModifierOperation operation) {
        MinecraftTypes.writeVarInt(buf, operation.ordinal());
    }

    public static Effect readEffect(ByteBuf buf) {
        return Effect.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeEffect(ByteBuf buf, Effect effect) {
        MinecraftTypes.writeVarInt(buf, effect.ordinal());
    }

    public static BlockBreakStage readBlockBreakStage(ByteBuf buf) {
        int stage = buf.readUnsignedByte();
        if (stage >= 0 && stage < 10) {
            return BlockBreakStage.STAGES[stage];
        } else {
            return BlockBreakStage.RESET;
        }
    }

    public static void writeBlockBreakStage(ByteBuf buf, BlockBreakStage stage) {
        if (stage == BlockBreakStage.RESET) {
            buf.writeByte(255);
        } else {
            buf.writeByte(stage.ordinal());
        }
    }

    public static BlockEntityType readBlockEntityType(ByteBuf buf) {
        int id = MinecraftTypes.readVarInt(buf);
        return Objects.requireNonNull(BlockEntityType.from(id), "Received invalid block entity type: " + id);
    }

    public static void writeBlockEntityType(ByteBuf buf, BlockEntityType type) {
        MinecraftTypes.writeEnum(buf, type);
    }

    public static LightUpdateData readLightUpdateData(ByteBuf buf) {
        BitSet skyYMask = BitSet.valueOf(MinecraftTypes.readByteArray(buf));
        BitSet blockYMask = BitSet.valueOf(MinecraftTypes.readByteArray(buf));
        BitSet emptySkyYMask = BitSet.valueOf(MinecraftTypes.readByteArray(buf));
        BitSet emptyBlockYMask = BitSet.valueOf(MinecraftTypes.readByteArray(buf));

        int skyUpdateSize = MinecraftTypes.readCount(buf, 1);
        List<byte[]> skyUpdates = new ArrayList<>(skyUpdateSize);
        for (int i = 0; i < skyUpdateSize; i++) {
            skyUpdates.add(MinecraftTypes.readByteArray(buf));
        }

        int blockUpdateSize = MinecraftTypes.readCount(buf, 1);
        List<byte[]> blockUpdates = new ArrayList<>(blockUpdateSize);
        for (int i = 0; i < blockUpdateSize; i++) {
            blockUpdates.add(MinecraftTypes.readByteArray(buf));
        }

        return new LightUpdateData(skyYMask, blockYMask, emptySkyYMask, emptyBlockYMask, skyUpdates, blockUpdates);
    }

    public static void writeLightUpdateData(ByteBuf buf, LightUpdateData data) {
        writeBitSet(buf, data.getSkyYMask());
        writeBitSet(buf, data.getBlockYMask());
        writeBitSet(buf, data.getEmptySkyYMask());
        writeBitSet(buf, data.getEmptyBlockYMask());

        MinecraftTypes.writeVarInt(buf, data.getSkyUpdates().size());
        for (byte[] array : data.getSkyUpdates()) {
            MinecraftTypes.writeByteArray(buf, array);
        }

        MinecraftTypes.writeVarInt(buf, data.getBlockUpdates().size());
        for (byte[] array : data.getBlockUpdates()) {
            MinecraftTypes.writeByteArray(buf, array);
        }
    }

    private static void writeBitSet(ByteBuf buf, BitSet bitSet) {
        MinecraftTypes.writeByteArray(buf, bitSet.toByteArray());
    }

    public static LevelEvent readLevelEvent(ByteBuf buf) {
        int id = buf.readInt();
        LevelEventType type = LevelEventType.from(id);
        if (type != null) {
            return type;
        }
        return new UnknownLevelEvent(id);
    }

    public static void writeLevelEvent(ByteBuf buf, LevelEvent event) {
        buf.writeInt(event.getId());
    }

    public static StatisticCategory readStatisticCategory(ByteBuf buf) {
        return StatisticCategory.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeStatisticCategory(ByteBuf buf, StatisticCategory category) {
        MinecraftTypes.writeEnum(buf, category);
    }

    public static SoundCategory readSoundCategory(ByteBuf buf) {
        return SoundCategory.from(MinecraftTypes.readVarInt(buf));
    }

    public static void writeSoundCategory(ByteBuf buf, SoundCategory category) {
        MinecraftTypes.writeEnum(buf, category);
    }

    public static EntityEvent readEntityEvent(ByteBuf buf) {
        int id = buf.readByte();
        EntityEventType type = EntityEventType.from(id);
        if (type != null) {
            return type;
        }
        return new UnknownEntityEvent(id);
    }

    public static void writeEntityEvent(ByteBuf buf, EntityEvent event) {
        buf.writeByte(event.getId());
    }

    public static Ingredient readRecipeIngredient(ByteBuf buf) {
        return new Ingredient(MinecraftTypes.readHolderSet(buf));
    }

    public static void writeRecipeIngredient(ByteBuf buf, Ingredient ingredient) {
        MinecraftTypes.writeHolderSet(buf, ingredient.getValues());
    }

    public static RecipeDisplay readRecipeDisplay(ByteBuf buf) {
        RecipeDisplayType type = RecipeDisplayType.from(MinecraftTypes.readVarInt(buf));
        RecipeDisplay display;
        switch (type) {
            case CRAFTING_SHAPELESS -> {
                List<SlotDisplay> ingredients = MinecraftTypes.readList(buf, MinecraftTypes::readSlotDisplay);
                SlotDisplay result = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay craftingStation = MinecraftTypes.readSlotDisplay(buf);

                display = new ShapelessCraftingRecipeDisplay(ingredients, result, craftingStation);
            }
            case CRAFTING_SHAPED -> {
                int width = MinecraftTypes.readVarInt(buf);
                int height = MinecraftTypes.readVarInt(buf);
                List<SlotDisplay> ingredients = MinecraftTypes.readList(buf, MinecraftTypes::readSlotDisplay);
                SlotDisplay result = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay craftingStation = MinecraftTypes.readSlotDisplay(buf);

                display = new ShapedCraftingRecipeDisplay(width, height, ingredients, result, craftingStation);
            }
            case FURNACE -> {
                SlotDisplay ingredient = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay fuel = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay result = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay craftingStation = MinecraftTypes.readSlotDisplay(buf);
                int duration = MinecraftTypes.readVarInt(buf);
                float experience = buf.readFloat();

                display = new FurnaceRecipeDisplay(ingredient, fuel, result, craftingStation, duration, experience);
            }
            case STONECUTTER -> {
                SlotDisplay input = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay result = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay craftingStation = MinecraftTypes.readSlotDisplay(buf);

                display = new StonecutterRecipeDisplay(input, result, craftingStation);
            }
            case SMITHING -> {
                SlotDisplay template = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay base = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay addition = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay result = MinecraftTypes.readSlotDisplay(buf);
                SlotDisplay craftingStation = MinecraftTypes.readSlotDisplay(buf);

                display = new SmithingRecipeDisplay(template, base, addition, result, craftingStation);
            }
            default -> throw new IllegalStateException("Unexpected value: " + type);
        }
        return display;
    }

    public static void writeRecipeDisplay(ByteBuf buf, RecipeDisplay display) {
        MinecraftTypes.writeVarInt(buf, display.getType().ordinal());
        switch (display.getType()) {
            case CRAFTING_SHAPELESS -> {
                ShapelessCraftingRecipeDisplay shapelessDisplay = (ShapelessCraftingRecipeDisplay) display;

                MinecraftTypes.writeList(buf, shapelessDisplay.ingredients(), MinecraftTypes::writeSlotDisplay);
                MinecraftTypes.writeSlotDisplay(buf, shapelessDisplay.result());
                MinecraftTypes.writeSlotDisplay(buf, shapelessDisplay.craftingStation());
            }
            case CRAFTING_SHAPED -> {
                ShapedCraftingRecipeDisplay shapedDisplay = (ShapedCraftingRecipeDisplay) display;

                MinecraftTypes.writeVarInt(buf, shapedDisplay.width());
                MinecraftTypes.writeVarInt(buf, shapedDisplay.height());
                MinecraftTypes.writeList(buf, shapedDisplay.ingredients(), MinecraftTypes::writeSlotDisplay);
                MinecraftTypes.writeSlotDisplay(buf, shapedDisplay.result());
                MinecraftTypes.writeSlotDisplay(buf, shapedDisplay.craftingStation());
            }
            case FURNACE -> {
                FurnaceRecipeDisplay furnaceDisplay = (FurnaceRecipeDisplay) display;

                MinecraftTypes.writeSlotDisplay(buf, furnaceDisplay.ingredient());
                MinecraftTypes.writeSlotDisplay(buf, furnaceDisplay.fuel());
                MinecraftTypes.writeSlotDisplay(buf, furnaceDisplay.result());
                MinecraftTypes.writeSlotDisplay(buf, furnaceDisplay.craftingStation());
                MinecraftTypes.writeVarInt(buf, furnaceDisplay.duration());
                buf.writeFloat(furnaceDisplay.experience());
            }
            case STONECUTTER -> {
                StonecutterRecipeDisplay stonecutterDisplay = (StonecutterRecipeDisplay) display;

                MinecraftTypes.writeSlotDisplay(buf, stonecutterDisplay.input());
                MinecraftTypes.writeSlotDisplay(buf, stonecutterDisplay.result());
                MinecraftTypes.writeSlotDisplay(buf, stonecutterDisplay.craftingStation());
            }
            case SMITHING -> {
                SmithingRecipeDisplay smithingDisplay = (SmithingRecipeDisplay) display;

                MinecraftTypes.writeSlotDisplay(buf, smithingDisplay.template());
                MinecraftTypes.writeSlotDisplay(buf, smithingDisplay.base());
                MinecraftTypes.writeSlotDisplay(buf, smithingDisplay.addition());
                MinecraftTypes.writeSlotDisplay(buf, smithingDisplay.result());
                MinecraftTypes.writeSlotDisplay(buf, smithingDisplay.craftingStation());
            }
        }
    }

    public static SlotDisplay readSlotDisplay(ByteBuf buf) {
        RecipeSlotType type = RecipeSlotType.from(MinecraftTypes.readVarInt(buf));
        SlotDisplay display;
        switch (type) {
            case EMPTY -> display = EmptySlotDisplay.INSTANCE;
            case ANY_FUEL -> display = new AnyFuelSlotDisplay();
            case WITH_ANY_POTION -> display = new WithAnyPotionSlotDisplay(MinecraftTypes.readSlotDisplay(buf));
            case ONLY_WITH_COMPONENT -> display = new OnlyWithComponentSlotDisplay(MinecraftTypes.readSlotDisplay(buf),
                DataComponentTypes.from(MinecraftTypes.readVarInt(buf)));
            case ITEM -> display = new ItemSlotDisplay(MinecraftTypes.readVarInt(buf));
            case ITEM_STACK -> display = new ItemStackSlotDisplay(MinecraftTypes.readItemStackTemplate(buf));
            case TAG -> display = new TagSlotDisplay(MinecraftTypes.readHolderSet(buf));
            case DYED -> display = new DyedSlotDisplay(MinecraftTypes.readSlotDisplay(buf), MinecraftTypes.readSlotDisplay(buf));
            case SMITHING_TRIM -> display = new SmithingTrimDemoSlotDisplay(MinecraftTypes.readSlotDisplay(buf), MinecraftTypes.readSlotDisplay(buf),
                MinecraftTypes.readHolder(buf, ItemTypes::readTrimPattern));
            case WITH_REMAINDER -> display = new WithRemainderSlotDisplay(MinecraftTypes.readSlotDisplay(buf), MinecraftTypes.readSlotDisplay(buf));
            case COMPOSITE -> display = new CompositeSlotDisplay(MinecraftTypes.readList(buf, MinecraftTypes::readSlotDisplay));
            default -> throw new IllegalStateException("Unexpected value: " + type);
        }
        return display;
    }

    public static void writeSlotDisplay(ByteBuf buf, SlotDisplay display) {
        MinecraftTypes.writeVarInt(buf, display.getType().ordinal());
        switch (display.getType()) {
            case WITH_ANY_POTION -> MinecraftTypes.writeSlotDisplay(buf, ((WithAnyPotionSlotDisplay)display).display());
            case ONLY_WITH_COMPONENT -> {
                OnlyWithComponentSlotDisplay onlyWithComponentSlotDisplay = (OnlyWithComponentSlotDisplay) display;

                MinecraftTypes.writeSlotDisplay(buf, onlyWithComponentSlotDisplay.source());
                MinecraftTypes.writeVarInt(buf, onlyWithComponentSlotDisplay.component().getId());
            }
            case ITEM -> MinecraftTypes.writeVarInt(buf, ((ItemSlotDisplay)display).item());
            case ITEM_STACK -> MinecraftTypes.writeItemStackTemplate(buf, ((ItemStackSlotDisplay)display).itemStack());
            case TAG -> MinecraftTypes.writeHolderSet(buf, ((TagSlotDisplay)display).holderSet());
            case DYED -> {
                DyedSlotDisplay dyedSlotDisplay = (DyedSlotDisplay) display;

                MinecraftTypes.writeSlotDisplay(buf, dyedSlotDisplay.dye());
                MinecraftTypes.writeSlotDisplay(buf, dyedSlotDisplay.target());
            }
            case SMITHING_TRIM -> {
                SmithingTrimDemoSlotDisplay smithingSlotDisplay = (SmithingTrimDemoSlotDisplay) display;

                MinecraftTypes.writeSlotDisplay(buf, smithingSlotDisplay.base());
                MinecraftTypes.writeSlotDisplay(buf, smithingSlotDisplay.material());
                MinecraftTypes.writeHolder(buf, smithingSlotDisplay.pattern(), ItemTypes::writeTrimPattern);
            }
            case WITH_REMAINDER -> {
                WithRemainderSlotDisplay remainderSlotDisplay = (WithRemainderSlotDisplay) display;

                MinecraftTypes.writeSlotDisplay(buf, remainderSlotDisplay.input());
                MinecraftTypes.writeSlotDisplay(buf, remainderSlotDisplay.remainder());
            }
            case COMPOSITE -> MinecraftTypes.writeList(buf, ((CompositeSlotDisplay)display).contents(), MinecraftTypes::writeSlotDisplay);
        }
    }

    public static @Nullable DebugInfo readDebugSubscriptionUpdate(ByteBuf buf, DebugSubscriptions type) {
        if (type == DebugSubscriptions.DEDICATED_SERVER_TICK_TIME) {
            // This throws an NPE in vanilla, currently just returning for leniency
            return DedicatedServerTickTimeInfo.INSTANCE;
        }

        if (buf.readBoolean()) {
            return MinecraftTypes.readDebugSubscription(buf, type);
        } else {
            return null;
        }
    }

    public static void writeDebugSubscriptionUpdate(ByteBuf buf, DebugSubscriptions type, @Nullable DebugInfo debugInfo) {
        if (type == DebugSubscriptions.DEDICATED_SERVER_TICK_TIME) {
            // This throws an NPE in vanilla, currently just returning for leniency
            return;
        }

        boolean present = debugInfo != null;
        buf.writeBoolean(present);
        if (!present) return;

        MinecraftTypes.writeDebugSubscription(buf, type, debugInfo);
    }

    public static @Nullable DebugInfo readDebugSubscription(ByteBuf buf, DebugSubscriptions type) {
        DebugInfo info;
        switch (type) {
            case BEES -> {
                Vector3i hivePos = MinecraftTypes.readNullable(buf, MinecraftTypes::readPosition);
                Vector3i flowerPos = MinecraftTypes.readNullable(buf, MinecraftTypes::readPosition);
                int travelTicks = MinecraftTypes.readVarInt(buf);
                List<Vector3i> blacklistedHives = MinecraftTypes.readList(buf, MinecraftTypes::readPosition);
                info = new DebugBeeInfo(hivePos, flowerPos, travelTicks, blacklistedHives);
            }
            case BRAINS -> {
                String name = MinecraftTypes.readString(buf);
                String profession = MinecraftTypes.readString(buf);
                int xp = buf.readInt();
                float health = buf.readFloat();
                float maxHealth = buf.readFloat();
                String inventory = MinecraftTypes.readString(buf);
                boolean wantsGolem = buf.readBoolean();
                int angerLevel = buf.readInt();
                List<String> activities = MinecraftTypes.readList(buf, MinecraftTypes::readString, false);
                List<String> behaviors = MinecraftTypes.readList(buf, MinecraftTypes::readString, false);
                List<String> memories = MinecraftTypes.readList(buf, MinecraftTypes::readString, false);
                List<String> gossips = MinecraftTypes.readList(buf, MinecraftTypes::readString, false);
                List<Vector3i> pois = MinecraftTypes.readList(buf, MinecraftTypes::readPosition, false);
                List<Vector3i> potentialPois = MinecraftTypes.readList(buf, MinecraftTypes::readPosition, false);
                info = new DebugBrainDump(name, profession, xp, health, maxHealth, inventory, wantsGolem, angerLevel,
                    activities, behaviors, memories, gossips, pois, potentialPois);
            }
            case BREEZES -> {
                OptionalInt attackTarget = buf.readBoolean() ? OptionalInt.of(MinecraftTypes.readVarInt(buf)) : OptionalInt.empty();
                Vector3i jumpTarget = MinecraftTypes.readNullable(buf, MinecraftTypes::readPosition);
                info = new DebugBreezeInfo(attackTarget, jumpTarget);
            }
            case GOAL_SELECTORS -> {
                List<DebugGoalInfo.DebugGoal> goals = MinecraftTypes.readList(buf, in -> {
                    int priority = MinecraftTypes.readVarInt(in);
                    boolean isRunning = in.readBoolean();
                    String name = MinecraftTypes.readString(in, 255);
                    return new DebugGoalInfo.DebugGoal(priority, isRunning, name);
                });
                info = new DebugGoalInfo(goals);
            }
            case ENTITY_PATHS -> {
                boolean reached = buf.readBoolean();
                int nextNodeIndex = buf.readInt();
                Vector3i target = MinecraftTypes.readPosition(buf);
                List<DebugPathInfo.Node> nodes = MinecraftTypes.readList(buf, MinecraftTypes::readDebugPathNode, false);

                List<DebugPathInfo.Node> targetNodes = MinecraftTypes.readList(buf, MinecraftTypes::readDebugPathNode);
                List<DebugPathInfo.Node> openSet = MinecraftTypes.readList(buf, MinecraftTypes::readDebugPathNode);
                List<DebugPathInfo.Node> closedSet = MinecraftTypes.readList(buf, MinecraftTypes::readDebugPathNode);

                DebugPathInfo.Path.DebugData debugData = new DebugPathInfo.Path.DebugData(targetNodes, openSet, closedSet);

                DebugPathInfo.Path path = new DebugPathInfo.Path(reached, nextNodeIndex, target, nodes, debugData);
                float maxNodeDistance = buf.readFloat();
                info = new DebugPathInfo(path, maxNodeDistance);
            }
            case ENTITY_BLOCK_INTERSECTIONS -> info = DebugEntityBlockIntersection.from(MinecraftTypes.readVarInt(buf));
            case BEE_HIVES -> {
                int blockType = MinecraftTypes.readVarInt(buf);
                int occupantCount =  MinecraftTypes.readVarInt(buf);
                int honeyLevel = MinecraftTypes.readVarInt(buf);
                boolean sedated = buf.readBoolean();
                info = new DebugHiveInfo(blockType, occupantCount, honeyLevel, sedated);
            }
            case POIS -> info = new DebugPoiInfo(MinecraftTypes.readPosition(buf), MinecraftTypes.readVarInt(buf), MinecraftTypes.readVarInt(buf));
            case REDSTONE_WIRE_ORIENTATIONS -> info = new DebugOrientationInfo(MinecraftTypes.readVarInt(buf));
            case VILLAGE_SECTIONS -> info = DebugVillageSectionsInfo.INSTANCE;
            case RAIDS -> info = new DebugRaidsInfo(MinecraftTypes.readList(buf, MinecraftTypes::readPosition));
            case STRUCTURES -> {
                List<DebugStructuresInfo.StructureInfo> structures = MinecraftTypes.readList(buf, in -> {
                    Vector3i min = MinecraftTypes.readPosition(in);
                    Vector3i max = MinecraftTypes.readPosition(in);
                    DebugStructuresInfo.BoundingBox boundingBox = new DebugStructuresInfo.BoundingBox(min, max);

                    List<DebugStructuresInfo.StructureInfo.Piece> pieces = MinecraftTypes.readList(in, bufx -> {
                        Vector3i pieceMin = MinecraftTypes.readPosition(bufx);
                        Vector3i pieceMax = MinecraftTypes.readPosition(bufx);
                        DebugStructuresInfo.BoundingBox pieceBoundingBox = new DebugStructuresInfo.BoundingBox(pieceMin, pieceMax);
                        boolean isStart = bufx.readBoolean();
                        return new DebugStructuresInfo.StructureInfo.Piece(pieceBoundingBox, isStart);
                    });
                    return new DebugStructuresInfo.StructureInfo(boundingBox, pieces);
                });
                info = new DebugStructuresInfo(structures);
            }
            case GAME_EVENT_LISTENERS -> info = new DebugGameEventListenerInfo(MinecraftTypes.readVarInt(buf));
            case NEIGHBOR_UPDATES -> info = new DebugNeighborUpdateInfo(MinecraftTypes.readPosition(buf));
            case GAME_EVENTS -> info = new DebugGameEventInfo(MinecraftTypes.readVarInt(buf), Vector3d.from(buf.readDouble(), buf.readDouble(), buf.readDouble()));
            default -> info = null;
        }
        return info;
    }

    public static void writeDebugSubscription(ByteBuf buf, DebugSubscriptions type, @Nullable DebugInfo debugInfo) {
        if (type == DebugSubscriptions.DEDICATED_SERVER_TICK_TIME || debugInfo == null) {
            // This throws an NPE in vanilla, currently just returning for leniency
            return;
        }

        switch (debugInfo.getType()) {
            case BEES -> {
                DebugBeeInfo beeInfo = (DebugBeeInfo) debugInfo;

                MinecraftTypes.writeNullable(buf, beeInfo.hivePos(), MinecraftTypes::writePosition);
                MinecraftTypes.writeNullable(buf, beeInfo.flowerPos(), MinecraftTypes::writePosition);
                MinecraftTypes.writeVarInt(buf, beeInfo.travelTicks());
                MinecraftTypes.writeList(buf, beeInfo.blacklistedHives(), MinecraftTypes::writePosition);
            }
            case BRAINS -> {
                DebugBrainDump brainDump = (DebugBrainDump) debugInfo;

                MinecraftTypes.writeString(buf, brainDump.name());
                MinecraftTypes.writeString(buf, brainDump.profession());
                buf.writeInt(brainDump.xp());
                buf.writeFloat(brainDump.health());
                buf.writeFloat(brainDump.maxHealth());
                MinecraftTypes.writeString(buf, brainDump.inventory());
                buf.writeBoolean(brainDump.wantsGolem());
                buf.writeInt(brainDump.angerLevel());
                MinecraftTypes.writeList(buf, brainDump.activities(), MinecraftTypes::writeString);
                MinecraftTypes.writeList(buf, brainDump.behaviors(), MinecraftTypes::writeString);
                MinecraftTypes.writeList(buf, brainDump.memories(), MinecraftTypes::writeString);
                MinecraftTypes.writeList(buf, brainDump.gossips(), MinecraftTypes::writeString);
                MinecraftTypes.writeList(buf, brainDump.pois(), MinecraftTypes::writePosition);
                MinecraftTypes.writeList(buf, brainDump.potentialPois(), MinecraftTypes::writePosition);
            }
            case BREEZES -> {
                DebugBreezeInfo breezeInfo = (DebugBreezeInfo) debugInfo;

                buf.writeBoolean(breezeInfo.attackTarget().isPresent());
                if (breezeInfo.attackTarget().isPresent()) {
                    MinecraftTypes.writeVarInt(buf, breezeInfo.attackTarget().getAsInt());
                }
                MinecraftTypes.writeNullable(buf, breezeInfo.jumpTarget(), MinecraftTypes::writePosition);
            }
            case GOAL_SELECTORS -> {
                DebugGoalInfo goalInfo = (DebugGoalInfo) debugInfo;

                MinecraftTypes.writeList(buf, goalInfo.goals(), (out, goal) -> {
                    MinecraftTypes.writeVarInt(out, goal.priority());
                    out.writeBoolean(goal.isRunning());
                    MinecraftTypes.writeString(out, goal.name());
                });
            }
            case ENTITY_PATHS -> {
                DebugPathInfo pathInfo = (DebugPathInfo) debugInfo;

                buf.writeBoolean(pathInfo.path().reached());
                buf.writeInt(pathInfo.path().nextNodeIndex());
                MinecraftTypes.writePosition(buf, pathInfo.path().target());
                MinecraftTypes.writeList(buf, pathInfo.path().nodes(), MinecraftTypes::writeDebugPathNode);
                MinecraftTypes.writeList(buf, pathInfo.path().debugData().targetNodes(), MinecraftTypes::writeDebugPathNode);
                MinecraftTypes.writeList(buf, pathInfo.path().debugData().openSet(), MinecraftTypes::writeDebugPathNode);
                MinecraftTypes.writeList(buf, pathInfo.path().debugData().closedSet(), MinecraftTypes::writeDebugPathNode);

                buf.writeFloat(pathInfo.maxNodeDistance());
            }
            case ENTITY_BLOCK_INTERSECTIONS -> MinecraftTypes.writeVarInt(buf, ((DebugEntityBlockIntersection) debugInfo).ordinal());
            case BEE_HIVES -> {
                DebugHiveInfo hiveInfo = (DebugHiveInfo) debugInfo;

                MinecraftTypes.writeVarInt(buf, hiveInfo.blockType());
                MinecraftTypes.writeVarInt(buf, hiveInfo.occupantCount());
                MinecraftTypes.writeVarInt(buf, hiveInfo.honeyLevel());
                buf.writeBoolean(hiveInfo.sedated());
            }
            case POIS -> {
                DebugPoiInfo poiInfo = (DebugPoiInfo) debugInfo;

                MinecraftTypes.writePosition(buf, poiInfo.pos());
                MinecraftTypes.writeVarInt(buf, poiInfo.poiType());
                MinecraftTypes.writeVarInt(buf, poiInfo.freeTicketCount());
            }
            case REDSTONE_WIRE_ORIENTATIONS -> MinecraftTypes.writeVarInt(buf, ((DebugOrientationInfo) debugInfo).orientationId());
            case RAIDS -> MinecraftTypes.writeList(buf, ((DebugRaidsInfo) debugInfo).positions(), MinecraftTypes::writePosition);
            case STRUCTURES -> {
                DebugStructuresInfo structuresInfo = (DebugStructuresInfo) debugInfo;

                MinecraftTypes.writeList(buf, structuresInfo.info(), (out, structureInfo) -> {
                    MinecraftTypes.writePosition(out, structureInfo.boundingBox().min());
                    MinecraftTypes.writePosition(out, structureInfo.boundingBox().max());
                    MinecraftTypes.writeList(out, structureInfo.pieces(), (bufx, pieceInfo) -> {
                        MinecraftTypes.writePosition(bufx, pieceInfo.boundingBox().min());
                        MinecraftTypes.writePosition(bufx, pieceInfo.boundingBox().max());
                        bufx.writeBoolean(pieceInfo.isStart());
                    });
                });
            }
            case GAME_EVENT_LISTENERS -> MinecraftTypes.writeVarInt(buf, ((DebugGameEventListenerInfo) debugInfo).listenerRadius());
            case NEIGHBOR_UPDATES -> MinecraftTypes.writePosition(buf, ((DebugNeighborUpdateInfo) debugInfo).pos());
            case GAME_EVENTS -> {
                DebugGameEventInfo gameEventInfo = (DebugGameEventInfo) debugInfo;

                MinecraftTypes.writeVarInt(buf, gameEventInfo.eventId());
                buf.writeDouble(gameEventInfo.pos().getX());
                buf.writeDouble(gameEventInfo.pos().getY());
                buf.writeDouble(gameEventInfo.pos().getZ());
            }
        }
    }

    public static DebugPathInfo.Node readDebugPathNode(ByteBuf buf) {
        int x = buf.readInt();
        int y = buf.readInt();
        int z = buf.readInt();
        float walkedDistance = buf.readFloat();
        float costMalus = buf.readFloat();
        boolean closed = buf.readBoolean();
        DebugPathInfo.PathType pathType = DebugPathInfo.PathType.from(MinecraftTypes.readVarInt(buf));
        float f = buf.readFloat();
        return new DebugPathInfo.Node(x, y, z, walkedDistance, costMalus, closed, pathType, f);
    }

    public static void writeDebugPathNode(ByteBuf buf, DebugPathInfo.Node node) {
        buf.writeInt(node.x());
        buf.writeInt(node.y());
        buf.writeInt(node.z());
        buf.writeFloat(node.walkedDistance());
        buf.writeFloat(node.costMalus());
        buf.writeBoolean(node.closed());
        MinecraftTypes.writeVarInt(buf, node.type().ordinal());
        buf.writeFloat(node.f());
    }

    public static DataPalette readDataPalette(ByteBuf buf, PaletteType paletteType, int registrySize) {
        int bitsPerEntry = buf.readByte() & 0xFF;
        Palette palette = MinecraftTypes.readPalette(buf, paletteType, bitsPerEntry);
        BitStorage storage;
        if (palette instanceof SingletonPalette) {
            storage = null;
        } else {
            storage = new BitStorage(bitsPerEntry, paletteType.getStorageSize());
            MinecraftTypes.readFixedSizeLongArray(buf, storage.getData());
        }

        return DataPalette.create(palette, storage, paletteType, registrySize);
    }

    public static void writeDataPalette(ByteBuf buf, DataPalette palette) {
        if (palette.getPalette() instanceof SingletonPalette) {
            buf.writeByte(0); // Bits per entry
            MinecraftTypes.writeVarInt(buf, palette.getPalette().idToState(0));
            return;
        }

        buf.writeByte(Objects.requireNonNull(palette.getStorage(), "DataPalette must have BitStorage if not singleton").getBitsPerEntry());

        if (!(palette.getPalette() instanceof GlobalPalette)) {
            int paletteLength = palette.getPalette().size();
            MinecraftTypes.writeVarInt(buf, paletteLength);
            for (int i = 0; i < paletteLength; i++) {
                MinecraftTypes.writeVarInt(buf, palette.getPalette().idToState(i));
            }
        }

        long[] data = palette.getStorage().getData();
        MinecraftTypes.writeFixedSizeLongArray(buf, data);
    }

    private static Palette readPalette(ByteBuf buf, PaletteType paletteType, int bitsPerEntry) {
        if (bitsPerEntry == 0) {
            return new SingletonPalette(MinecraftTypes.readVarInt(buf));
        }
        if (bitsPerEntry <= paletteType.getMinBitsPerEntry()) {
            return new ListPalette(bitsPerEntry, buf);
        } else if (bitsPerEntry <= paletteType.getMaxBitsPerEntry()) {
            return new MapPalette(bitsPerEntry, buf);
        } else {
            return GlobalPalette.INSTANCE;
        }
    }

    public static ChunkSection readChunkSection(ByteBuf buf, int blockStateRegistrySize, int biomeRegistrySize) {
        int blockCount = buf.readShort();
        int fluidCount = buf.readShort();

        DataPalette blockStatePalette = MinecraftTypes.readDataPalette(buf, PaletteType.BLOCK_STATE, blockStateRegistrySize);
        DataPalette biomePalette = MinecraftTypes.readDataPalette(buf, PaletteType.BIOME, biomeRegistrySize);
        return new ChunkSection(blockCount, fluidCount, blockStatePalette, biomePalette);
    }

    public static void writeChunkSection(ByteBuf buf, ChunkSection section) {
        buf.writeShort(section.getBlockCount());
        buf.writeShort(section.getFluidCount());
        MinecraftTypes.writeDataPalette(buf, section.getBlockData());
        MinecraftTypes.writeDataPalette(buf, section.getBiomeData());
    }

    public static <E extends Enum<E>> EnumSet<E> readEnumSet(ByteBuf buf, Class<E> type) {
        E[] values = type.getEnumConstants();
        BitSet bitSet = MinecraftTypes.readFixedBitSet(buf, values.length);
        EnumSet<E> result = EnumSet.noneOf(type);

        for (int i = 0; i < values.length; i++) {
            if (bitSet.get(i)) {
                result.add(values[i]);
            }
        }

        return result;
    }

    public static <E extends Enum<E>> void writeEnumSet(ByteBuf buf, EnumSet<E> enumSet, E[] values) {
        BitSet bitSet = new BitSet(values.length);

        for (int i = 0; i < values.length; i++) {
            bitSet.set(i, enumSet.contains(values[i]));
        }

        MinecraftTypes.writeFixedBitSet(buf, bitSet, values.length);
    }

    public static BitSet readFixedBitSet(ByteBuf buf, int length) {
        byte[] bytes = new byte[-Math.floorDiv(-length, 8)];
        buf.readBytes(bytes);
        return BitSet.valueOf(bytes);
    }

    public static void writeFixedBitSet(ByteBuf buf, BitSet bitSet, int length) {
        if (bitSet.length() > length) {
            throw new IllegalArgumentException("BitSet is larger than expected size (" + bitSet.length() + " > " + length + ")");
        } else {
            byte[] bytes = bitSet.toByteArray();
            buf.writeBytes(Arrays.copyOf(bytes, -Math.floorDiv(-length, 8)));
        }
    }

    public static void writePlayerName(ByteBuf buf, String name) {
        if (name.length() > 16) {
            throw new IllegalArgumentException("Player name exceeds 16 characters");
        }
        MinecraftTypes.writeString(buf, name);
    }

    public static GameProfile readStaticGameProfile(ByteBuf buf) {
        GameProfile profile = new GameProfile(MinecraftTypes.readUUID(buf), MinecraftTypes.readString(buf, 16));
        profile.setProperties(MinecraftTypes.readList(buf, MinecraftTypes::readProperty));
        return profile;
    }

    public static void writeStaticGameProfile(ByteBuf buf, GameProfile profile) {
        MinecraftTypes.writeUUID(buf, Objects.requireNonNull(profile.getId(), "static game profile must have UUID"));
        MinecraftTypes.writePlayerName(buf, Objects.requireNonNull(profile.getName(), "static game profile must have name"));
        MinecraftTypes.writeList(buf, profile.getProperties(), MinecraftTypes::writeProperty);
    }

    public static GameProfile readDynamicGameProfile(ByteBuf buf) {
        String name = MinecraftTypes.readNullable(buf, in -> MinecraftTypes.readString(in, 16));
        UUID id = MinecraftTypes.readNullable(buf, MinecraftTypes::readUUID);
        GameProfile profile = new GameProfile(id, name);

        List<GameProfile.Property> properties = MinecraftTypes.readList(buf, MinecraftTypes::readProperty);
        profile.setProperties(properties);

        return profile;
    }

    public static void writeDynamicGameProfile(ByteBuf buf, GameProfile profile) {
        MinecraftTypes.writeNullable(buf, profile.getName(), MinecraftTypes::writePlayerName);
        MinecraftTypes.writeNullable(buf, profile.getId(), MinecraftTypes::writeUUID);

        MinecraftTypes.writeList(buf, profile.getProperties(), MinecraftTypes::writeProperty);
    }

    public static ResolvableFloat readResolvableFloat(ByteBuf buf) {
        boolean constant = buf.readBoolean();
        if (constant)
            return new ResolvableFloat(true, buf.readFloat(), null);
        else
            return new ResolvableFloat(false, 0, MinecraftTypes.readResourceLocation(buf));
    }

    public static void writeResolvableFloat(ByteBuf buf, ResolvableFloat number) {
        buf.writeBoolean(number.isConstant());
        if (number.isConstant()) {
            buf.writeFloat(number.value());
        } else {
            MinecraftTypes.writeResourceLocation(buf, Objects.requireNonNull(number.key(), "ResolvableFloat must have key if not constant"));
        }
    }

    public static ResolvableInt readResolvableInt(ByteBuf buf) {
        boolean constant = buf.readBoolean();
        if (constant)
            return new ResolvableInt(true, buf.readInt(), null);
        else
            return new ResolvableInt(false, 0, MinecraftTypes.readResourceLocation(buf));
    }

    public static void writeResolvableInt(ByteBuf buf, ResolvableInt number) {
        buf.writeBoolean(number.isConstant());
        if (number.isConstant()) {
            buf.writeInt(number.value());
        } else {
            MinecraftTypes.writeResourceLocation(buf, Objects.requireNonNull(number.key(), "ResolvableInt must have key if not constant"));
        }
    }

    public static ResolvableProfile readResolvableProfile(ByteBuf buf) {
        boolean dynamic = !buf.readBoolean();
        GameProfile profile = dynamic ? MinecraftTypes.readDynamicGameProfile(buf) : MinecraftTypes.readStaticGameProfile(buf);
        Key body = MinecraftTypes.readNullable(buf, MinecraftTypes::readResourceLocation);
        Key cape = MinecraftTypes.readNullable(buf, MinecraftTypes::readResourceLocation);
        Key elytra = MinecraftTypes.readNullable(buf, MinecraftTypes::readResourceLocation);
        TextureModel model = MinecraftTypes.readNullable(buf, in -> {
            return in.readBoolean() ? TextureModel.SLIM : TextureModel.WIDE;
        });
        return new ResolvableProfile(profile, body, cape, elytra, model, dynamic);
    }

    public static void writeResolvableProfile(ByteBuf buf, ResolvableProfile profile) {
        buf.writeBoolean(!profile.isDynamic());
        if (!profile.isDynamic()) {
            MinecraftTypes.writeStaticGameProfile(buf, profile.getProfile());
        } else {
            MinecraftTypes.writeDynamicGameProfile(buf, profile.getProfile());
        }

        MinecraftTypes.writeNullable(buf, profile.getBody(), MinecraftTypes::writeResourceLocation);
        MinecraftTypes.writeNullable(buf, profile.getCape(), MinecraftTypes::writeResourceLocation);
        MinecraftTypes.writeNullable(buf, profile.getElytra(), MinecraftTypes::writeResourceLocation);
        MinecraftTypes.writeNullable(buf, profile.getModel(), (out, model) -> out.writeBoolean(model == TextureModel.SLIM));
    }

    public static GameProfile.Property readProperty(ByteBuf buf) {
        String name = MinecraftTypes.readString(buf);
        String value = MinecraftTypes.readString(buf);
        String signature = MinecraftTypes.readNullable(buf, MinecraftTypes::readString);
        return new GameProfile.Property(name, value, signature);
    }

    public static void writeProperty(ByteBuf buf, GameProfile.Property property) {
        MinecraftTypes.writeString(buf, property.getName());
        MinecraftTypes.writeString(buf, property.getValue());
        MinecraftTypes.writeNullable(buf, property.getSignature(), MinecraftTypes::writeString);
    }

    public static Sound readSound(ByteBuf buf) {
        return MinecraftTypes.readById(buf, BuiltinSound::from, MinecraftTypes::readSoundEvent);
    }

    public static void writeSound(ByteBuf buf, Sound sound) {
        if (sound instanceof CustomSound) {
            MinecraftTypes.writeVarInt(buf, 0);
            MinecraftTypes.writeSoundEvent(buf, sound);
        } else {
            MinecraftTypes.writeVarInt(buf, ((BuiltinSound)sound).ordinal() + 1);
        }
    }

    public static <T> T readById(ByteBuf buf, IntFunction<T> registry, Function<ByteBuf, T> custom) {
        int id = MinecraftTypes.readVarInt(buf);
        if (id == 0) {
            return custom.apply(buf);
        }
        return registry.apply(id - 1);
    }

    public static CustomSound readSoundEvent(ByteBuf buf) {
        String name = MinecraftTypes.readString(buf);
        boolean isNewSystem = buf.readBoolean();
        return new CustomSound(name, isNewSystem, isNewSystem ? buf.readFloat() : 16.0F);
    }

    public static void writeSoundEvent(ByteBuf buf, Sound soundEvent) {
        writeString(buf, soundEvent.getName());
        buf.writeBoolean(soundEvent.isNewSystem());
        if (soundEvent.isNewSystem()) {
            buf.writeFloat(soundEvent.getRange());
        }
    }


}
