package dev.peckandperch.chicken;

/** Spec §6: when roosters crow and which of two rivals backs off. */
public final class RoosterRules {

    public static final long DAY_TICKS = 24000;
    public static final long CROW_WINDOW_END = 200;
    public static final int MAX_CROW_DELAY = 100;
    /** {@code lastCrowDay} of a rooster that never crowed. */
    public static final long NEVER = Long.MIN_VALUE;
    public static final double RIVAL_RADIUS = 6.0;
    public static final int RETREAT_DISTANCE = 10;
    public static final float PREDATOR_AVOID_RADIUS = 8.0F;

    private RoosterRules() {
    }

    public static long day(long clockTicks) {
        return Math.floorDiv(clockTicks, DAY_TICKS);
    }

    public static boolean inCrowWindow(long clockTicks) {
        return Math.floorMod(clockTicks, DAY_TICKS) <= CROW_WINDOW_END;
    }

    /** Any other day than the last crow counts, so {@code /time set} backwards does not silence the rooster. */
    public static boolean shouldCrow(long clockTicks, long lastCrowDay) {
        return inCrowWindow(clockTicks) && day(clockTicks) != lastCrowDay;
    }

    public static boolean isYounger(long hatched, int id, long otherHatched, int otherId) {
        return hatched != otherHatched ? hatched > otherHatched : id > otherId;
    }
}
