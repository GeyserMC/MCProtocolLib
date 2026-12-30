package org.geysermc.mcprotocollib.protocol.data.game.level.notify;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.jspecify.annotations.Nullable;

public enum DemoMessageValue implements GameEventValue {
    WELCOME(0),
    MOVEMENT_CONTROLS(101),
    JUMP_CONTROL(102),
    INVENTORY_CONTROL(103),
    SCREENSHOT_CONTROL(104);

    public record Unknown(float value) implements GameEventValue {
    }

    private final int id;

    DemoMessageValue(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    private static final Int2ObjectMap<DemoMessageValue> VALUES = new Int2ObjectOpenHashMap<>();

    public static @Nullable DemoMessageValue from(float id) {
        return id == (int) id ? VALUES.get((int) id) : null;
    }

    static {
        for (DemoMessageValue value : values()) {
            VALUES.put(value.id, value);
        }
    }
}
