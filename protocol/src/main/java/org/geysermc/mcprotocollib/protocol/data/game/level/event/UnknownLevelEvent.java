package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import lombok.Value;

@Value
public class UnknownLevelEvent implements LevelEvent {
    int id;
}
