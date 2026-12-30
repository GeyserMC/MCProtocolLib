package org.geysermc.mcprotocollib.protocol.data.game.entity.metadata;

import lombok.Data;

@Data
public class VillagerData {
    private final int type;
    private final int profession;
    private final int level;

    public VillagerData(int type, int profession, int level) {
        this.type = type;
        this.profession = profession;
        this.level = Math.max(1, level);
    }
}
