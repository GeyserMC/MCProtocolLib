package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class DispenseBehaviorTest {
    @Test
    void registryReference() {
        roundTrip("minecraft:default");
    }

    @Test
    void inlineBehavior() {
        roundTrip(NbtMap.builder().putString("type", "minecraft:default").build());
    }

    private void roundTrip(Object value) {
        ByteBuf buf = Unpooled.buffer();
        try {
            MinecraftTypes.writeAnyTag(buf, value);
            var component = DataComponentTypes.DISPENSE_BEHAVIOR.readDataComponent(buf);
            assertEquals(value, component.getValue());
            assertFalse(buf.isReadable());

            buf.clear();
            DataComponentTypes.DISPENSE_BEHAVIOR.writeDataComponent(buf, component.getValue());
            assertEquals(value, MinecraftTypes.readAnyTagOrThrow(buf));
            assertFalse(buf.isReadable());
        } finally {
            buf.release();
        }
    }
}
