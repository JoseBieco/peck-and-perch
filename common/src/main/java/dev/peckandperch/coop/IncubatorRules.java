package dev.peckandperch.coop;

/** Extras §4.1: an incubator hatches fertile eggs in one day, cracking them in three steps. */
public final class IncubatorRules {

    public static final int HATCH_TICKS = 24000;
    public static final int SLOTS = 4;
    public static final int CRACK_STAGES = 3;
    public static final int LIGHT = 3;

    private IncubatorRules() {
    }

    public static boolean accepts(boolean fertile) {
        return fertile;
    }

    /** 1 for the first third of the time, 2 for the second, 3 for the last. */
    public static int crackStage(int progress) {
        return Math.min(CRACK_STAGES, 1 + progress * CRACK_STAGES / HATCH_TICKS);
    }

    public static int comparator(int eggs) {
        return Math.round(eggs * 15 / (float) SLOTS);
    }
}
