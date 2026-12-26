package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ElectricSparkData implements LevelEventData {
    UNRESTRICTED(-1),
    X(0),
    Y(1),
    Z(2);

    private final int id;

    public static LevelEventData from(int id) {
        return switch (id) {
            case -1 -> UNRESTRICTED;
            case 0 -> X;
            case 1 -> Y;
            case 2 -> Z;
            default -> new UnknownLevelEventData(id);
        };
    }
}
