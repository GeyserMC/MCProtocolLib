package org.geysermc.mcprotocollib.protocol.data;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundRecipeBookSettingsPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundRecipeBookSettingsPacket.TypeSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeSettingsTest {
    @Test
    void exposeSettingsForEachStation() {
        TypeSettings open = new TypeSettings(true, false);
        TypeSettings filtering = new TypeSettings(false, true);
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ClientboundRecipeBookSettingsPacket(open, filtering, open, filtering).serialize(buffer);
            ClientboundRecipeBookSettingsPacket decoded = new ClientboundRecipeBookSettingsPacket(buffer);
            assertTrue(decoded.getCrafting().open());
            assertFalse(decoded.getBlastFurnace().filtering());
            assertTrue(decoded.getFurnace().filtering());
            assertFalse(decoded.getSmoker().open());
        } finally {
            buffer.release();
        }
    }
}
