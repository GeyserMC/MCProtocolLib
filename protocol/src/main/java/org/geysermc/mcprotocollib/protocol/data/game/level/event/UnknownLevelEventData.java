package org.geysermc.mcprotocollib.protocol.data.game.level.event;

import lombok.Value;

@Value
public class UnknownLevelEventData implements LevelEventData {
    int data;
}
