package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreboardPositionTest {
    @ParameterizedTest
    @ValueSource(ints = {-1, 19, 127})
    void displaysUnknownSlotsInThePlayerList(int slot) {
        ByteBuf buffer = Unpooled.buffer();
        try {
            MinecraftTypes.writeVarInt(buffer, slot);
            MinecraftTypes.writeString(buffer, "kills");
            ClientboundSetDisplayObjectivePacket packet = new ClientboundSetDisplayObjectivePacket(buffer);
            assertEquals(ScoreboardPosition.PLAYER_LIST, packet.getPosition());
            assertEquals("kills", packet.getName());
        } finally {
            buffer.release();
        }
    }
}
