package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.cloudburstmc.math.vector.Vector3d;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.WeightedList;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.Particle;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.Sound;
import org.jspecify.annotations.Nullable;

@Data
@With
@AllArgsConstructor
public class ClientboundExplodePacket implements MinecraftPacket {
    private final Vector3d center;
    private final float radius;
    private final int blockCount;
    private final @Nullable Particle explosionParticle;
    private final @Nullable Sound explosionSound;
    private final WeightedList<BlockParticleInfo> blockParticles;

    public ClientboundExplodePacket(ByteBuf in) {
        this.center = Vector3d.from(in.readDouble(), in.readDouble(), in.readDouble());
        this.radius = in.readFloat();
        this.blockCount = in.readInt();
        this.explosionParticle = MinecraftTypes.readNullable(in, MinecraftTypes::readParticle);
        this.explosionSound = MinecraftTypes.readNullable(in, MinecraftTypes::readSound);
        this.blockParticles = new WeightedList<>(in, BlockParticleInfo::new);
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeDouble(this.center.getX());
        out.writeDouble(this.center.getY());
        out.writeDouble(this.center.getZ());
        out.writeFloat(radius);
        out.writeInt(blockCount);
        MinecraftTypes.writeNullable(out, this.explosionParticle, MinecraftTypes::writeParticle);
        MinecraftTypes.writeNullable(out, this.explosionSound, MinecraftTypes::writeSound);
        blockParticles.write(out, BlockParticleInfo::write);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }

    public record BlockParticleInfo(Particle particle, float scaling, float speed) {

        public BlockParticleInfo(ByteBuf in) {
            this(MinecraftTypes.readParticle(in), in.readFloat(), in.readFloat());
        }

        public void write(ByteBuf out) {
            MinecraftTypes.writeParticle(out, particle);
            out.writeFloat(scaling);
            out.writeFloat(speed);
        }
    }
}
