package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundCommandSuggestionPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandSuggestionTest {
    @Test
    void rejectSuggestionsTooLongForTheReader() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            String command = "x".repeat(32500);
            new ServerboundCommandSuggestionPacket(1, command).serialize(buffer);
            assertEquals(command, new ServerboundCommandSuggestionPacket(buffer).getText());
            assertThrows(IllegalArgumentException.class, () ->
                    new ServerboundCommandSuggestionPacket(1, command + "x").serialize(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }
}
