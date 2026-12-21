package dev.peckandperch.coop;

/** Portinhola §3–§5: who goes through the coop door, and when it is open. Plain values, tested without a world. */
public final class CoopDoorRules {

    public static final long DAY_TICKS = 24000;
    /** Chickens look for a perch from dusk ({@code isNight}), so they get about 1000 ticks to go in. */
    public static final long CLOSE_TIME = 13000;
    /** Most ticks between two checks, so {@code /time set} reaches the door soon. */
    public static final int RECHECK_TICKS = 100;

    private CoopDoorRules() {
    }

    /** One rule for collision and pathfinding, so they never disagree. */
    public static boolean passes(boolean passerType, boolean hasPassenger, boolean open) {
        return open && passerType && !hasPassenger;
    }

    /** Only a body smaller than the passage gets through it. */
    public static boolean fits(double width, double height, double holeWidth, double holeHeight) {
        return width < holeWidth && height < holeHeight;
    }

    public static boolean night(long dayTime) {
        return Math.floorMod(dayTime, DAY_TICKS) >= CLOSE_TIME;
    }

    /** Redstone, then manual, then the clock; with no day cycle only the first two act. */
    public static boolean open(long dayTime, boolean hasDayCycle, boolean powered, boolean manual, boolean openNow) {
        if (powered) {
            return true;
        }
        if (manual || !hasDayCycle) {
            return openNow;
        }
        return !night(dayTime);
    }

    /** The manual override lasts until the phase (day or night) changes. */
    public static boolean manualAfter(boolean manual, boolean nightBefore, boolean nightNow) {
        return manual && nightBefore == nightNow;
    }

    public static int ticksToNextCheck(long dayTime) {
        long t = Math.floorMod(dayTime, DAY_TICKS);
        long toTransition = t < CLOSE_TIME ? CLOSE_TIME - t : DAY_TICKS - t;
        return (int) Math.min(toTransition, RECHECK_TICKS);
    }
}
