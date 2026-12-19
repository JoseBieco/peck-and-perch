package dev.peckandperch.nest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NestHopperRuleTest {

    @Test
    void idleAllowsAnyEgg() {
        assertTrue(NestHopperRule.canExtract(BroodState.IDLE, true));
        assertTrue(NestHopperRule.canExtract(BroodState.IDLE, false));
    }

    @Test
    void broodyBlocksFertile() {
        assertFalse(NestHopperRule.canExtract(BroodState.BROODY, true));
    }

    @Test
    void broodyAllowsInfertile() {
        assertTrue(NestHopperRule.canExtract(BroodState.BROODY, false));
    }

    @Test
    void coolingAllowsAnyEgg() {
        assertTrue(NestHopperRule.canExtract(BroodState.COOLING, true));
    }

    @Test
    void noInsertFromAnyFace() {
        assertFalse(NestHopperRule.canInsert());
    }
}
