package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatTypeDecoration;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatTypeDecoration.Parameter;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Miscellaneous tests for reading and writing classes to/from the network
 */
public class NetworkDataTests {

    @Test
    public void testChatDecorationParameterIds() {
        // Empty translation key, three parameter IDs in MCPL declaration order and an empty style.
        byte[] bytes = {0, 3, 2, 0, 1, 10, 0};
        ByteBuf buf = Unpooled.copiedBuffer(bytes);
        try {
            ChatTypeDecoration decoration = MinecraftTypes.readChatTypeDecoration(buf);
            assertEquals(List.of(Parameter.CONTENT, Parameter.SENDER, Parameter.TARGET), decoration.parameters());
            assertEquals(0, buf.readableBytes());

            buf.clear();
            MinecraftTypes.writeChatTypeDecoration(buf, decoration);
            assertArrayEquals(bytes, ByteBufUtil.getBytes(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    public void testUnknownChatDecorationParameterIds() {
        assertEquals(Parameter.SENDER, Parameter.fromId(-1));
        assertEquals(Parameter.SENDER, Parameter.fromId(Integer.MAX_VALUE));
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
