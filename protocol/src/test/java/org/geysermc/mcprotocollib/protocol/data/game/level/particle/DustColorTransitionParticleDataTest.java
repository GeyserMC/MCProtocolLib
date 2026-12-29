package org.geysermc.mcprotocollib.protocol.data.game.level.particle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DustColorTransitionParticleDataTest {
    @Test
    void comparesBothColorsAndScale() {
        var redToGreen = new DustColorTransitionParticleData(0xff0000, 1, 0x00ff00);
        assertEquals(redToGreen, new DustColorTransitionParticleData(0xff0000, 1, 0x00ff00));
        assertNotEquals(redToGreen, new DustColorTransitionParticleData(0xff0000, 1, 0x0000ff));
        assertNotEquals(redToGreen, new DustColorTransitionParticleData(0x0000ff, 1, 0x00ff00));
        assertNotEquals(redToGreen, new DustColorTransitionParticleData(0xff0000, 2, 0x00ff00));
        assertNotEquals(new DustParticleData(0xff0000, 1), redToGreen);
    }
}
