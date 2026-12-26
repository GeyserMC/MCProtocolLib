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

    @Test
    void dynamicProfilesCompareTheIdentifierAndSkinPatch() {
        ResolvableProfile named = new ResolvableProfile(new GameProfile((UUID) null, "Player"));
        ResolvableProfile same = new ResolvableProfile(new GameProfile((UUID) null, "Player"));
        assertTrue(named.isDynamic());
        assertEquals(named, same);
        assertEquals(named.hashCode(), same.hashCode());
        assertNotEquals(named, new ResolvableProfile(new GameProfile((UUID) null, "Other")));
        assertNotEquals(named, named.withCape(Key.key("minecraft:cape")));

        UUID id = UUID.randomUUID();
        ResolvableProfile byId = new ResolvableProfile(new GameProfile(id, null));
        assertEquals(byId, new ResolvableProfile(new GameProfile(id, null)));
        assertNotEquals(byId, named);
        assertNotEquals(byId, new ResolvableProfile(new GameProfile(UUID.randomUUID(), null)));
    }

    @Test
    void partialProfilesWithPropertiesAreStatic() {
        GameProfile profile = new GameProfile((UUID) null, "Player");
        profile.setProperties(List.of(new Property("textures", "one")));
        ResolvableProfile first = new ResolvableProfile(profile);
        assertFalse(first.isDynamic());
        assertNotEquals(first, new ResolvableProfile(new GameProfile((UUID) null, "Player")));

        GameProfile other = new GameProfile((UUID) null, "Player");
        other.setProperties(List.of(new Property("textures", "two")));
        assertNotEquals(first, new ResolvableProfile(other));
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

        ResolvableProfile profile = new ResolvableProfile(first);
        ResolvableProfile reordered = new ResolvableProfile(second);
        assertEquals(profile, reordered);
        assertEquals(profile.hashCode(), reordered.hashCode());
        assertNotEquals(profile, reordered.withPartial(true));
        assertNotEquals(profile, reordered.withBody(Key.key("minecraft:skin")));

        second.setProperties(List.of(b, other, a));
        assertNotEquals(profile, new ResolvableProfile(second));
        second.setProperties(List.of(new Property("textures", "one"), other, b));
        assertNotEquals(profile, new ResolvableProfile(second));
    }
}
