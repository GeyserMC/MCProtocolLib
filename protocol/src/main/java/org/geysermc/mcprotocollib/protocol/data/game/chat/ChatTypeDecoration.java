package org.geysermc.mcprotocollib.protocol.data.game.chat;

import org.cloudburstmc.nbt.NbtMap;

import java.util.List;

// Here for implementation if one wants to cache the Style tag while we don't have DFU Codecs.
public interface ChatTypeDecoration {
    String translationKey();

    List<Parameter> parameters();

    NbtMap style();

    enum Parameter {
        CONTENT(2),
        SENDER(0),
        TARGET(1);

        public static final Parameter[] VALUES = values();
        private static final Parameter[] BY_ID = new Parameter[VALUES.length];

        static {
            for (Parameter parameter : VALUES) {
                BY_ID[parameter.id] = parameter;
            }
        }

        private final int id;

        Parameter(int id) {
            this.id = id;
        }

        public int getId() {
            return this.id;
        }

        public static Parameter fromId(int id) {
            return id >= 0 && id < BY_ID.length ? BY_ID[id] : BY_ID[0];
        }
    }
}
