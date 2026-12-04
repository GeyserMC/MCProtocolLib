package org.geysermc.mcprotocollib.protocol.data.game.command;

public enum SuggestionType {
    ASK_SERVER,
    AVAILABLE_SOUNDS,
    SUMMONABLE_ENTITIES,
    POST_EFFECTS,
    LITERAL;

    private static final SuggestionType[] VALUES = values();

    public static SuggestionType from(int id) {
        return VALUES[id];
    }
}
