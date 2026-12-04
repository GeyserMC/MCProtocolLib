package org.geysermc.mcprotocollib.protocol.data.game.command.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.regex.Pattern;

@Data
@AllArgsConstructor
public class PatternStringProperties implements CommandProperties {
    private final Pattern pattern;
    private final @Nullable Component errorMessage;
}
