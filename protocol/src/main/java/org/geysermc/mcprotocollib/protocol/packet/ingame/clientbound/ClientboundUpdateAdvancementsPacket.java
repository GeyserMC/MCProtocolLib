package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement.DisplayData;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement.DisplayData.AdvancementType;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@With
@AllArgsConstructor
public class ClientboundUpdateAdvancementsPacket implements MinecraftPacket {
    private static final int FLAG_HAS_BACKGROUND_TEXTURE = 0x01;
    private static final int FLAG_SHOW_TOAST = 0x02;
    private static final int FLAG_HIDDEN = 0x04;

    private final boolean reset;
    private final Advancement[] advancements;
    private final String[] removedAdvancements;
    /** A null criterion value means the criterion has not been achieved. */
    private final Map<String, Map<String, @Nullable Long>> progress;
    private final boolean showAdvancements;

    public Map<String, @Nullable Long> getProgress(String advancementId) {
        return this.progress.get(advancementId);
    }

    public @Nullable Long getCriterionDate(String advancementId, String criterionId) {
        Map<String, @Nullable Long> progress = this.getProgress(advancementId);
        return progress == null ? null : progress.get(criterionId);
    }

    /** @deprecated Use {@link #getCriterionDate} to distinguish missing dates from -1 ms. */
    @Deprecated
    public long getAchievedDate(String advancementId, String criterionId) {
        Long date = this.getCriterionDate(advancementId, criterionId);
        return date == null ? -1 : date;
    }

    public ClientboundUpdateAdvancementsPacket(ByteBuf in) {
        this.reset = in.readBoolean();

        this.advancements = new Advancement[MinecraftTypes.readVarInt(in)];
        for (int i = 0; i < this.advancements.length; i++) {
            String id = MinecraftTypes.readString(in);
            String parentId = MinecraftTypes.readNullable(in, MinecraftTypes::readString);
            DisplayData displayData = MinecraftTypes.readNullable(in, buf -> {
                Component title = MinecraftTypes.readComponent(buf);
                Component description = MinecraftTypes.readComponent(buf);
                ItemStack icon = MinecraftTypes.readItemStackTemplate(buf);
                AdvancementType advancementType = AdvancementType.from(MinecraftTypes.readVarInt(buf));

                int flags = buf.readInt();
                boolean hasBackgroundTexture = (flags & FLAG_HAS_BACKGROUND_TEXTURE) != 0;
                boolean showToast = (flags & FLAG_SHOW_TOAST) != 0;
                boolean hidden = (flags & FLAG_HIDDEN) != 0;

                String backgroundTexture = hasBackgroundTexture ? MinecraftTypes.readString(buf) : null;

                return new DisplayData(title, description, icon, advancementType, showToast, hidden, backgroundTexture);
            });

            List<List<String>> requirements = MinecraftTypes.readList(in, buf -> MinecraftTypes.readList(buf, MinecraftTypes::readString), false);

            boolean sendTelemetryEvent = in.readBoolean();
            float posX = in.readFloat();
            float posY = in.readFloat();

            this.advancements[i] = new Advancement(id, requirements, parentId, displayData, sendTelemetryEvent, posX, posY);
        }

        this.removedAdvancements = new String[MinecraftTypes.readVarInt(in)];
        for (int i = 0; i < this.removedAdvancements.length; i++) {
            this.removedAdvancements[i] = MinecraftTypes.readString(in);
        }

        this.progress = new HashMap<>();
        int progressCount = MinecraftTypes.readVarInt(in);
        for (int i = 0; i < progressCount; i++) {
            String advancementId = MinecraftTypes.readString(in);

            Map<String, @Nullable Long> advancementProgress = new HashMap<>();
            int criterionCount = MinecraftTypes.readVarInt(in);
            for (int j = 0; j < criterionCount; j++) {
                String criterionId = MinecraftTypes.readString(in);
                Long achievedDate = MinecraftTypes.readNullable(in, ByteBuf::readLong);
                advancementProgress.put(criterionId, achievedDate);
            }

            this.progress.put(advancementId, advancementProgress);
        }

        this.showAdvancements = in.readBoolean();
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeBoolean(this.reset);

        MinecraftTypes.writeVarInt(out, this.advancements.length);
        for (Advancement advancement : this.advancements) {
            MinecraftTypes.writeString(out, advancement.getId());
            if (advancement.getParentId() != null) {
                out.writeBoolean(true);
                MinecraftTypes.writeString(out, advancement.getParentId());
            } else {
                out.writeBoolean(false);
            }

            MinecraftTypes.writeNullable(out, advancement.getDisplayData(), (buf, data) -> {
                MinecraftTypes.writeComponent(buf, data.getTitle());
                MinecraftTypes.writeComponent(buf, data.getDescription());
                MinecraftTypes.writeItemStackTemplate(buf, data.getIcon());
                MinecraftTypes.writeVarInt(buf, data.getAdvancementType().ordinal());

                int flags = 0;
                if (data.getBackgroundTexture() != null) {
                    flags |= FLAG_HAS_BACKGROUND_TEXTURE;
                }

                if (data.isShowToast()) {
                    flags |= FLAG_SHOW_TOAST;
                }

                if (data.isHidden()) {
                    flags |= FLAG_HIDDEN;
                }

                buf.writeInt(flags);

                if (data.getBackgroundTexture() != null) {
                    MinecraftTypes.writeString(buf, data.getBackgroundTexture());
                }
            });

            MinecraftTypes.writeList(out, advancement.getRequirements(), (buf, requirement) -> MinecraftTypes.writeList(buf, requirement, MinecraftTypes::writeString));

            out.writeBoolean(advancement.isSendsTelemetryEvent());
            out.writeFloat(advancement.getPosX());
            out.writeFloat(advancement.getPosY());
        }

        MinecraftTypes.writeVarInt(out, this.removedAdvancements.length);
        for (String id : this.removedAdvancements) {
            MinecraftTypes.writeString(out, id);
        }

        MinecraftTypes.writeVarInt(out, this.progress.size());
        for (Map.Entry<String, Map<String, @Nullable Long>> advancement : this.progress.entrySet()) {
            MinecraftTypes.writeString(out, advancement.getKey());
            Map<String, @Nullable Long> advancementProgress = advancement.getValue();
            MinecraftTypes.writeVarInt(out, advancementProgress.size());
            for (Map.Entry<String, @Nullable Long> criterion : advancementProgress.entrySet()) {
                MinecraftTypes.writeString(out, criterion.getKey());
                MinecraftTypes.writeNullable(out, criterion.getValue(), ByteBuf::writeLong);
            }
        }

        out.writeBoolean(this.showAdvancements);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
