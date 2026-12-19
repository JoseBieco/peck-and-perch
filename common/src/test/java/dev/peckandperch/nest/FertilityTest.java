package dev.peckandperch.nest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FertilityTest {

    @Test
    void fertileWithoutRuleAlways() {
        assertTrue(Fertility.isFertile(false, false));
        assertTrue(Fertility.isFertile(false, true));
    }

    @Test
    void fertileNeedsRooster() {
        assertTrue(Fertility.isFertile(true, true));
        assertFalse(Fertility.isFertile(true, false));
    }
}
