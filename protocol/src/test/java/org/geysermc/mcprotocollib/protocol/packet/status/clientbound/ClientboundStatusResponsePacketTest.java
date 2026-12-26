package org.geysermc.mcprotocollib.protocol.packet.status.clientbound;

import com.google.gson.JsonObject;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftCodec;
import org.geysermc.mcprotocollib.protocol.data.status.PlayerInfo;
import org.geysermc.mcprotocollib.protocol.data.status.ServerStatusInfo;
import org.geysermc.mcprotocollib.protocol.data.status.VersionInfo;
import org.geysermc.mcprotocollib.protocol.packet.PacketTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ClientboundStatusResponsePacketTest extends PacketTest {
    @Test
    void missingDescriptionDefaultsToEmptyText() {
        ClientboundStatusResponsePacket packet = new ClientboundStatusResponsePacket(new JsonObject());
        ServerStatusInfo info = packet.parseInfo();
        assertEquals(Component.empty(), info.getDescription());
        assertFalse(packet.withInfo(info).getData().has("description"));
    }

    @BeforeEach
    public void setup() {
        this.setPackets(new ClientboundStatusResponsePacket(
                new ServerStatusInfo(
                        Component.text("Description"),
                        new PlayerInfo(100, 10, new ArrayList<>(
                            Collections.singleton(new GameProfile(UUID.randomUUID(), "Username"))
                        )),
                        new VersionInfo(MinecraftCodec.CODEC.getMinecraftVersion(), MinecraftCodec.CODEC.getProtocolVersion()),
                        null,
                        false,
                        null
                )
        ));
    }
}
