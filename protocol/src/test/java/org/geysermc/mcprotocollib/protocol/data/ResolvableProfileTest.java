package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ResolvableProfileTest {
    @Test
    void partialProfilesKeepTheirWireFormatRegardlessOfLookup() {
        UUID id = UUID.randomUUID();
        for (GameProfile profile : List.of(new GameProfile(id, "Player"), new GameProfile(id, null),
                new GameProfile((UUID) null, "Player"), new GameProfile((UUID) null, null))) {
            for (boolean hasProperties : List.of(false, true)) {
                if (hasProperties) {
                    profile.setProperties(List.of(new GameProfile.Property("textures", "value")));
                }
                ByteBuf input = Unpooled.buffer();
                ByteBuf output = Unpooled.buffer();
                try {
                    MinecraftTypes.writeResolvableProfile(input, new ResolvableProfile(profile, null, null, null, null, true));
                    assertFalse(input.getBoolean(0));
                    ResolvableProfile decoded = MinecraftTypes.readResolvableProfile(input.duplicate());
                    assertTrue(decoded.isPartial());
                    assertEquals(!hasProperties && (profile.getId() == null ^ profile.getName() == null), decoded.isDynamic());
                    MinecraftTypes.writeResolvableProfile(output, decoded);
                    assertEquals(input, output);
                } finally {
                    input.release();
                    output.release();
                }
            }
        }
    }
}
