package dev.peckandperch.coop;

/** Extras §4.2: how full a feeder looks and what a comparator reads from it. */
public final class FeederRules {

    public static final int CAPACITY = 64;
    public static final int MAX_FILL = 3;
    public static final double CHICK_RADIUS = 8;
    public static final double HOME_SEARCH_RADIUS = 16;
    public static final int HOME_RADIUS = 8;
    public static final int CHICK_MEAL_INTERVAL = 1200;
    public static final int HOME_INTERVAL = 100;
    /** A broody hen with a feeder near her nest is back after this long (extras §4.2). */
    public static final int BROODY_BREAK_NEAR_FEEDER = 100;

    private FeederRules() {
    }

    public static int fillLevel(int seeds) {
        return seeds <= 0 ? 0 : 1 + (seeds - 1) * MAX_FILL / CAPACITY;
    }

    public static int comparator(int seeds) {
        return seeds <= 0 ? 0 : 1 + (seeds - 1) * 14 / (CAPACITY - 1);
    }
}
