package dev.peckandperch.nest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EggRotTest {

    @Test
    void infertileEggRotsAfterThreeDays() {
        assertFalse(EggRot.shouldRot(false, 1000, 1000 + EggRot.ROT_TICKS - 1));
        assertTrue(EggRot.shouldRot(false, 1000, 1000 + EggRot.ROT_TICKS));
    }

    @Test
    void fertileEggNeverRots() {
        assertFalse(EggRot.shouldRot(true, 0, 10L * EggRot.ROT_TICKS));
    }
}
