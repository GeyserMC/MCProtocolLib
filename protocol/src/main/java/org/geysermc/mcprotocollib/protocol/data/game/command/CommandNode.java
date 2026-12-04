package org.geysermc.mcprotocollib.protocol.data.game.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.geysermc.mcprotocollib.protocol.data.game.command.properties.CommandProperties;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.OptionalInt;

@Data
@AllArgsConstructor
public class CommandNode {
    /**
     * Type of command.
     */
    private final CommandType type;

    /**
     * Whether the node is executable.
     */
    private final boolean executable;

    /**
     * Whether restricted commands are allowed.
     */
    private final boolean allowsRestricted;

    /**
     * Child node indices.
     */
    private final int [] childIndices;

    /**
     * Redirect index, or empty if none is set.
     */
    private final OptionalInt redirectIndex;

    /**
     * Name of the node, if type is LITERAL or ARGUMENT.
     */
    private final @Nullable String name;

    /**
     * Node parser, if type is ARGUMENT.
     */
    private final @Nullable CommandParser parser;

    /**
     * Command properties, if type is ARGUMENT and the parser has properties.
     */
    private final @Nullable CommandProperties properties;

    /**
     * Suggestions type, if present.
     */
    private final @Nullable SuggestionType suggestionType;

    /**
     * A list of literal command suggestions, if present.
     */
    private final @Nullable List<String> literalSuggestions;
}
