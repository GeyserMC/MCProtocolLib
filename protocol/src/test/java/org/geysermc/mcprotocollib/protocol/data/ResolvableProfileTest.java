package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.GameProfile.Property;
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
                    MinecraftTypes.writeResolvableProfile(input, ResolvableProfile.of(profile, null, null, null, null, true));
                    assertFalse(input.getBoolean(0));
                    ResolvableProfile decoded = MinecraftTypes.readResolvableProfile(input.duplicate());
                    assertTrue(decoded.isPartial());
                    assertEquals(!hasProperties && (profile.getId() == null ^ profile.getName() == null), decoded instanceof ResolvableProfile.Dynamic);
                    MinecraftTypes.writeResolvableProfile(output, decoded);
                    assertEquals(input, output);
                } finally {
                    input.release();
                    output.release();
                }
            }
        }
    }

    @Test
    void dynamicProfilesCompareTheIdentifierAndSkinPatch() {
        ResolvableProfile named = ResolvableProfile.of(new GameProfile((UUID) null, "Player"));
        ResolvableProfile same = ResolvableProfile.of(new GameProfile((UUID) null, "Player"));
        assertInstanceOf(ResolvableProfile.Dynamic.class, named);
        assertEquals(named, same);
        assertEquals(named.hashCode(), same.hashCode());
        assertNotEquals(named, ResolvableProfile.of(new GameProfile((UUID) null, "Other")));
        assertNotEquals(named, ResolvableProfile.of(named.getProfile(), null, Key.key("minecraft:cape"), null, null, true));

        UUID id = UUID.randomUUID();
        ResolvableProfile byId = ResolvableProfile.of(new GameProfile(id, null));
        assertEquals(byId, ResolvableProfile.of(new GameProfile(id, null)));
        assertNotEquals(byId, named);
        assertNotEquals(byId, ResolvableProfile.of(new GameProfile(UUID.randomUUID(), null)));
    }

    @Test
    void partialProfilesWithPropertiesAreStatic() {
        GameProfile profile = new GameProfile((UUID) null, "Player");
        profile.setProperties(List.of(new Property("textures", "one")));
        ResolvableProfile first = ResolvableProfile.of(profile);
        assertInstanceOf(ResolvableProfile.Static.class, first);
        assertNotEquals(first, ResolvableProfile.of(new GameProfile((UUID) null, "Player")));

        GameProfile other = new GameProfile((UUID) null, "Player");
        other.setProperties(List.of(new Property("textures", "two")));
        assertNotEquals(first, ResolvableProfile.of(other));
    }

    @Test
    void staticProfilesComparePropertiesByNameAndKeepOrderWithinEachName() {
        UUID id = UUID.randomUUID();
        GameProfile first = new GameProfile(id, "Player");
        GameProfile second = new GameProfile(id, "Player");
        Property a = new Property("textures", "one", "signature");
        Property b = new Property("textures", "two");
        Property other = new Property("other", "value");
        first.setProperties(List.of(a, other, b));
        second.setProperties(List.of(other, new Property("textures", "one", "signature"), b));

        ResolvableProfile profile = ResolvableProfile.of(first);
        ResolvableProfile reordered = ResolvableProfile.of(second);
        assertEquals(profile, reordered);
        assertEquals(profile.hashCode(), reordered.hashCode());
        assertNotEquals(profile, ResolvableProfile.of(second, null, null, null, null, true));
        assertNotEquals(profile, ResolvableProfile.of(second, Key.key("minecraft:skin"), null, null, null, false));

        second.setProperties(List.of(b, other, a));
        assertNotEquals(profile, ResolvableProfile.of(second));
        second.setProperties(List.of(new Property("textures", "one"), other, b));
        assertNotEquals(profile, ResolvableProfile.of(second));
    }
}
