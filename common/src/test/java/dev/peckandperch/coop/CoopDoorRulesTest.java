package dev.peckandperch.coop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Portinhola §3, §4 and §5: who goes through the coop door, and when it is open. */
class CoopDoorRulesTest {

    @Test
    void chickenPassesOpenDoor() {
        assertTrue(CoopDoorRules.passes(true, false, true));
    }

    @Test
    void closedDoorBlocksChicken() {
        assertFalse(CoopDoorRules.passes(true, false, false));
    }

    @Test
    void openDoorBlocksFoxAndAnyoneElse() {
        assertFalse(CoopDoorRules.passes(false, false, true));
    }

    @Test
    void chickenJockeyIsBlocked() {
        assertFalse(CoopDoorRules.passes(true, true, true));
    }

    @Test
    void onlyAChickFitsThePassage() {
        double hole = 6 / 16.0, high = 8 / 16.0;
        assertTrue(CoopDoorRules.fits(0.2, 0.35, hole, high), "chick");
        assertFalse(CoopDoorRules.fits(0.4, 0.7, hole, high), "adult chicken");
    }

    private static boolean auto(long dayTime, boolean openNow) {
        return CoopDoorRules.open(dayTime, true, false, false, openNow);
    }

    @Test
    void opensAtZeroAndClosesAt13000() {
        assertTrue(auto(0, false));
        assertTrue(auto(12999, false));
        assertFalse(auto(13000, true));
        assertFalse(auto(23999, true));
        assertTrue(auto(24000, false));
    }

    @Test
    void keepsItsStateBetweenTransitions() {
        for (long t = 0; t < 13000; t += 500) {
            assertTrue(auto(t, true));
        }
        for (long t = 13000; t < 24000; t += 500) {
            assertFalse(auto(t, false));
        }
    }

    @Test
    void clockPastManyDaysOrNegativeStillWraps() {
        assertTrue(auto(5 * 24000 + 100, false));
        assertFalse(auto(-1, true));
    }

    @Test
    void redstoneBeatsManualBeatsAutomatic() {
        assertTrue(CoopDoorRules.open(18000, true, true, true, false), "powered opens even manually closed at night");
        assertFalse(CoopDoorRules.open(6000, true, false, true, false), "manual close holds by day");
        assertTrue(CoopDoorRules.open(18000, true, false, true, true), "manual open holds at night");
    }

    @Test
    void manualEndsAtTheNextTransition() {
        assertTrue(CoopDoorRules.manualAfter(true, false, false));
        assertFalse(CoopDoorRules.manualAfter(true, false, true));
        assertFalse(CoopDoorRules.manualAfter(true, true, false));
        assertFalse(CoopDoorRules.manualAfter(false, false, false));
    }

    @Test
    void withoutDayCycleTheAutomaticChangesNothing() {
        assertTrue(CoopDoorRules.open(18000, false, false, false, true));
        assertFalse(CoopDoorRules.open(6000, false, false, false, false));
    }

    @Test
    void nightStartsAt13000() {
        assertFalse(CoopDoorRules.night(12999));
        assertTrue(CoopDoorRules.night(13000));
        assertFalse(CoopDoorRules.night(24000));
    }

    @Test
    void nextCheckIsTheTransitionOrAtMost100Ticks() {
        assertEquals(100, CoopDoorRules.ticksToNextCheck(0));
        assertEquals(10, CoopDoorRules.ticksToNextCheck(12990));
        assertEquals(1, CoopDoorRules.ticksToNextCheck(23999));
        assertEquals(100, CoopDoorRules.ticksToNextCheck(13000));
    }
}
