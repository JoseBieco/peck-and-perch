package dev.peckandperch.perch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PerchSeatsTest {

    private static final double E = 1e-9;

    @Test
    void barRunsAlongXWhenFacingNorthOrSouth() {
        for (boolean northSouth : new boolean[]{true}) {
            assertArrayEquals(new double[]{0.2, PerchSeats.BAR_TOP, 0.5}, PerchSeats.seat(northSouth, 0), E);
            assertArrayEquals(new double[]{0.5, PerchSeats.BAR_TOP, 0.5}, PerchSeats.seat(northSouth, 1), E);
            assertArrayEquals(new double[]{0.8, PerchSeats.BAR_TOP, 0.5}, PerchSeats.seat(northSouth, 2), E);
        }
    }

    @Test
    void barRunsAlongZWhenFacingEastOrWest() {
        assertArrayEquals(new double[]{0.5, PerchSeats.BAR_TOP, 0.2}, PerchSeats.seat(false, 0), E);
        assertArrayEquals(new double[]{0.5, PerchSeats.BAR_TOP, 0.8}, PerchSeats.seat(false, 2), E);
    }

    @Test
    void barTopIs13Pixels() {
        assertArrayEquals(new double[]{13 / 16.0}, new double[]{PerchSeats.BAR_TOP}, E);
    }

    @Test
    void onlyThreeSeats() {
        assertThrows(IllegalArgumentException.class, () -> PerchSeats.seat(true, 3));
        assertThrows(IllegalArgumentException.class, () -> PerchSeats.seat(true, -1));
    }
}
