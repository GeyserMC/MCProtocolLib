package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.PotionContents;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Miscellaneous tests for reading and writing classes to/from the network
 */
public class NetworkDataTests {

    @Test
    public void distinguishAbsentColorFromSignedPotionColor() {
        PotionContents absent = new PotionContents(-1, OptionalInt.empty(), List.of(), null);
        PotionContents colored = absent.toBuilder().customColor(OptionalInt.of(-1)).build();
        assertNotEquals(absent, colored);

        ByteBuf buffer = Unpooled.buffer();
        try {
            ItemTypes.writePotionContents(buffer, colored);
            assertEquals(OptionalInt.of(-1), ItemTypes.readPotionContents(buffer).getCustomColor());
        } finally {
            buffer.release();
        }
    }

    @Test
    public void testEffects() {
        for (Effect effect : Effect.VALUES) {
            ByteBuf buf = Unpooled.buffer();
            MinecraftTypes.writeEffect(buf, effect);

            assertEquals(effect, MinecraftTypes.readEffect(buf));
        }
    }
}
