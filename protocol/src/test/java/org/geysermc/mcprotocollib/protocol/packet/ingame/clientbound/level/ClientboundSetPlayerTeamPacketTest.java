package org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.CollisionRule;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.NameTagVisibility;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.TeamAction;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.TeamColor;
import org.geysermc.mcprotocollib.protocol.packet.PacketTest;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetPlayerTeamPacket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

public class ClientboundSetPlayerTeamPacketTest extends PacketTest {

    @Test
    public void countsOnlyPlayerNamesWrittenToThePacket() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundSetPlayerTeamPacket("team", TeamAction.ADD_PLAYER, new String[]{"Alice", null, "Bob"}).serialize(buffer);
            assertArrayEquals(new String[]{"Alice", "Bob"}, new ClientboundSetPlayerTeamPacket(buffer).getPlayers());
        } finally {
            buffer.release();
        }
    }

    @BeforeEach
    public void setup() {
        // Test nameTagVisibility and collisionRule encoding/decoding
        this.setPackets(
                new ClientboundSetPlayerTeamPacket("dummy", Component.empty(), Component.empty(), Component.empty(),
                        true, false, NameTagVisibility.NEVER, CollisionRule.PUSH_OWN_TEAM, TeamColor.WHITE),
                new ClientboundSetPlayerTeamPacket("dummy", Component.empty(), Component.empty(), Component.empty(),
                        false, true, NameTagVisibility.HIDE_FOR_OTHER_TEAMS, CollisionRule.PUSH_OTHER_TEAMS, TeamColor.RED)
        );
    }
}
