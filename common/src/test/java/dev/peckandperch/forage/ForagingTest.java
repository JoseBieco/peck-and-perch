package dev.peckandperch.forage;

import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForagingTest {

    @Test
    void cooldownStaysBetween6000And12000() {
        Random random = new Random(42);
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (int i = 0; i < 10_000; i++) {
            int cooldown = Foraging.cooldown(random::nextInt);
            min = Math.min(min, cooldown);
            max = Math.max(max, cooldown);
        }
        assertEquals(6000, min);
        assertEquals(12000, max);
    }

    @Test
    void specValues() {
        assertEquals(400, Foraging.START_CHANCE);
        assertEquals(40, Foraging.DURATION_TICKS);
        assertEquals(20, Foraging.WEAR_CHANCE);
        assertTrue(Foraging.DURATION_TICKS > 0);
    }
}
