package dev.peckandperch.chicken;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoosterRulesTest {

    @Test
    void crowWindowIsTheFirst200TicksOfEachDay() {
        assertTrue(RoosterRules.inCrowWindow(0));
        assertTrue(RoosterRules.inCrowWindow(200));
        assertFalse(RoosterRules.inCrowWindow(201));
        assertFalse(RoosterRules.inCrowWindow(23999));
        assertTrue(RoosterRules.inCrowWindow(3 * 24000 + 150));
    }

    @Test
    void dayIndex() {
        assertEquals(0, RoosterRules.day(23999));
        assertEquals(1, RoosterRules.day(24000));
        assertEquals(5, RoosterRules.day(5 * 24000 + 100));
    }

    @Test
    void crowsOncePerDay() {
        long dawn = 7 * 24000 + 50;
        assertTrue(RoosterRules.shouldCrow(dawn, RoosterRules.NEVER));
        assertFalse(RoosterRules.shouldCrow(dawn, 7));
        assertFalse(RoosterRules.shouldCrow(7 * 24000 + 5000, 6));
        assertTrue(RoosterRules.shouldCrow(8 * 24000 + 10, 7));
    }

    @Test
    void timeSetBackStillCrowsOnTheNextDawn() {
        assertTrue(RoosterRules.shouldCrow(2 * 24000 + 10, 9));
    }

    @Test
    void youngerIsTheLaterHatchedThenTheHigherId() {
        assertTrue(RoosterRules.isYounger(500, 1, 100, 2));
        assertFalse(RoosterRules.isYounger(100, 2, 500, 1));
        assertTrue(RoosterRules.isYounger(100, 9, 100, 3));
        assertFalse(RoosterRules.isYounger(100, 3, 100, 9));
    }

    @Test
    void specValues() {
        assertEquals(100, RoosterRules.MAX_CROW_DELAY);
        assertEquals(6.0, RoosterRules.RIVAL_RADIUS);
        assertEquals(10, RoosterRules.RETREAT_DISTANCE);
        assertEquals(8.0F, RoosterRules.PREDATOR_AVOID_RADIUS);
    }
}
