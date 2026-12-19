package dev.peckandperch.forage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WormBaitTest {

    @Test
    void noWormKeepsLure() {
        assertEquals(0, WormBait.lureSpeed(0, false));
        assertEquals(200, WormBait.lureSpeed(200, false));
    }

    @Test
    void wormAddsOneLureLevel() {
        assertEquals(100, WormBait.lureSpeed(0, true));
        assertEquals(300, WormBait.lureSpeed(200, true));
    }

    @Test
    void stacksOnlyUpToLureThree() {
        assertEquals(300, WormBait.lureSpeed(300, true));
        assertEquals(300, WormBait.lureSpeed(250, true));
    }

    @Test
    void neverLowersAnAboveVanillaLure() {
        assertEquals(500, WormBait.lureSpeed(500, true));
    }
}
