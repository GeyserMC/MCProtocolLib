package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement.DisplayData;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement.DisplayData.AdvancementType;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;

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
    private final Key[] removedAdvancements;
    private final Map<Key, Map<String, Long>> progress;
    private final boolean showAdvancements;

    public Map<String, Long> getProgress(Key advancementId) {
        return this.progress.get(advancementId);
    }

    public long getAchievedDate(Key advancementId, String criterionId) {
        Map<String, Long> progress = this.getProgress(advancementId);
        if (progress == null || !progress.containsKey(criterionId)) {
            return -1;
        }

        return progress.get(criterionId);
    }

    public ClientboundUpdateAdvancementsPacket(ByteBuf in) {
        this.reset = in.readBoolean();

        this.advancements = new Advancement[MinecraftTypes.readCount(in, 1)];
        for (int i = 0; i < this.advancements.length; i++) {
            Key id = MinecraftTypes.readResourceLocation(in);
            Key parentId = MinecraftTypes.readNullable(in, MinecraftTypes::readResourceLocation);
            DisplayData displayData = MinecraftTypes.readNullable(in, buf -> {
                Component title = MinecraftTypes.readComponent(buf);
                Component description = MinecraftTypes.readComponent(buf);
                ItemStack icon = MinecraftTypes.readItemStackTemplate(buf);
                AdvancementType advancementType = AdvancementType.from(MinecraftTypes.readVarInt(buf));

                int flags = buf.readInt();
                boolean hasBackgroundTexture = (flags & FLAG_HAS_BACKGROUND_TEXTURE) != 0;
                boolean showToast = (flags & FLAG_SHOW_TOAST) != 0;
                boolean hidden = (flags & FLAG_HIDDEN) != 0;

                Key backgroundTexture = hasBackgroundTexture ? MinecraftTypes.readResourceLocation(buf) : null;

                return new DisplayData(title, description, icon, advancementType, showToast, hidden, backgroundTexture);
            });

            List<List<String>> requirements = MinecraftTypes.readList(in, buf -> MinecraftTypes.readList(buf, MinecraftTypes::readString), false);

            boolean sendTelemetryEvent = in.readBoolean();
            float posX = in.readFloat();
            float posY = in.readFloat();

            this.advancements[i] = new Advancement(id, requirements, parentId, displayData, sendTelemetryEvent, posX, posY);
        }

        this.removedAdvancements = new Key[MinecraftTypes.readCount(in, 1)];
        for (int i = 0; i < this.removedAdvancements.length; i++) {
            this.removedAdvancements[i] = MinecraftTypes.readResourceLocation(in);
        }

        this.progress = new HashMap<>();
        int progressCount = MinecraftTypes.readVarInt(in);
        for (int i = 0; i < progressCount; i++) {
            Key advancementId = MinecraftTypes.readResourceLocation(in);

            Map<String, Long> advancementProgress = new HashMap<>();
            int criterionCount = MinecraftTypes.readVarInt(in);
            for (int j = 0; j < criterionCount; j++) {
                String criterionId = MinecraftTypes.readString(in);
                long achievedDate = in.readBoolean() ? in.readLong() : -1;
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
            MinecraftTypes.writeResourceLocation(out, advancement.getId());
            if (advancement.getParentId() != null) {
                out.writeBoolean(true);
                MinecraftTypes.writeResourceLocation(out, advancement.getParentId());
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
                    MinecraftTypes.writeResourceLocation(buf, data.getBackgroundTexture());
                }
            });

            MinecraftTypes.writeList(out, advancement.getRequirements(), (buf, requirement) -> MinecraftTypes.writeList(buf, requirement, MinecraftTypes::writeString));

            out.writeBoolean(advancement.isSendsTelemetryEvent());
            out.writeFloat(advancement.getPosX());
            out.writeFloat(advancement.getPosY());
        }

        MinecraftTypes.writeVarInt(out, this.removedAdvancements.length);
        for (Key id : this.removedAdvancements) {
            MinecraftTypes.writeResourceLocation(out, id);
        }

        MinecraftTypes.writeVarInt(out, this.progress.size());
        for (Map.Entry<Key, Map<String, Long>> advancement : this.progress.entrySet()) {
            MinecraftTypes.writeResourceLocation(out, advancement.getKey());
            Map<String, Long> advancementProgress = advancement.getValue();
            MinecraftTypes.writeVarInt(out, advancementProgress.size());
            for (Map.Entry<String, Long> criterion : advancementProgress.entrySet()) {
                MinecraftTypes.writeString(out, criterion.getKey());
                if (criterion.getValue() != -1) {
                    out.writeBoolean(true);
                    out.writeLong(criterion.getValue());
                } else {
                    out.writeBoolean(false);
                }
            }
        }

        out.writeBoolean(this.showAdvancements);
    }

    @Override
    public boolean shouldRunOnGameThread() {
        return true;
    }
}
