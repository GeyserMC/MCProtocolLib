package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BreakPotionEventData implements LevelEventData {
    /** The splash particle color. Vanilla uses the low 24 bits as RGB. */
    private final int color;

    /**
     * @deprecated Use {@link #getColor()}. The event carries a color, not a potion ID.
     */
    @Deprecated
    public int getPotionId() {
        return this.color;
    }
}
