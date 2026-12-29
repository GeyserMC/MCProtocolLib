package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BreakPotionEventData implements LevelEventData {
    /** The splash particle color. Vanilla uses the low 24 bits as RGB. */
    private final int color;
}
