package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
@With
@AllArgsConstructor
public class ClientboundMoveEntityPosRotPacket implements MinecraftPacket {
    private final int entityId;
    private final boolean onGround;
    private final int stepCount;
    private final boolean startImmediately;
    private final @Nullable List<DeltaStep> steps;
    private final double moveX;
    private final double moveY;
    private final double moveZ;
    private final float yaw;
    private final float pitch;

    public ClientboundMoveEntityPosRotPacket(ByteBuf in) {
        this.entityId = MinecraftTypes.readVarInt(in);
        int properties = MinecraftTypes.readVarInt(in);
        this.onGround = (properties & 1) != 0;
        this.stepCount = properties >>> 1;
        if (this.stepCount <= 0) {
            this.startImmediately = false;
            this.steps = null;
            this.moveX = in.readShort() / 4096D;
            this.moveY = in.readShort() / 4096D;
            this.moveZ = in.readShort() / 4096D;
            this.yaw = MinecraftTypes.readPackedDegrees(in);
            this.pitch = MinecraftTypes.readPackedDegrees(in);
            return;
        } else {
            this.moveX = 0;
            this.moveY = 0;
            this.moveZ = 0;
        }

        this.startImmediately = in.readBoolean();
        int maxSteps = in.readableBytes() / 7;
        if (this.stepCount > maxSteps) {
            throw new IllegalArgumentException("Number of steps " + this.stepCount + " is larger than allowed " + maxSteps);
        }

        this.steps = new ArrayList<>(this.stepCount);
        for (int i = 0; i < this.stepCount; i++) {
            int ticks = MinecraftTypes.readVarInt(in);
            double moveX = in.readShort() / 4096D;
            double moveY = in.readShort() / 4096D;
            double moveZ = in.readShort() / 4096D;
            this.steps.add(new DeltaStep(ticks, moveX, moveY, moveZ));
        }

        this.yaw = MinecraftTypes.readPackedDegrees(in);
        this.pitch = MinecraftTypes.readPackedDegrees(in);
    }

    public ClientboundMoveEntityPosRotPacket withSteps(@Nullable List<DeltaStep> steps) {
        return new ClientboundMoveEntityPosRotPacket(this.entityId, this.onGround, steps == null ? 0 : steps.size(),
            this.startImmediately, steps, this.moveX, this.moveY, this.moveZ, this.yaw, this.pitch);
    }

    @Override
    public void serialize(ByteBuf out) {
        if (this.stepCount != (this.steps == null ? 0 : this.steps.size())) {
            throw new IllegalArgumentException("Movement step count does not match the step list");
        }

        MinecraftTypes.writeVarInt(out, this.entityId);
        MinecraftTypes.writeVarInt(out, (this.onGround ? 1 : 0) | this.stepCount << 1);

        if (this.stepCount <= 0) {
            out.writeShort((int) (this.moveX * 4096));
            out.writeShort((int) (this.moveY * 4096));
            out.writeShort((int) (this.moveZ * 4096));
        } else {
            out.writeBoolean(this.startImmediately);

            for (DeltaStep step : Objects.requireNonNull(this.steps, "steps must not be null if stepCount is above 0")) {
                MinecraftTypes.writeVarInt(out, step.ticks());
                out.writeShort((int) (step.moveX() * 4096));
                out.writeShort((int) (step.moveY() * 4096));
                out.writeShort((int) (step.moveZ() * 4096));
            }
        }

        MinecraftTypes.writePackedDegrees(out, this.yaw);
        MinecraftTypes.writePackedDegrees(out, this.pitch);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }

    public record DeltaStep(int ticks, double moveX, double moveY, double moveZ) {
    }
}
