package dev.peckandperch.forage;

/** Spec §3 "Minhoca": a worm in the off hand acts as one more Lure level, up to Lure III. */
public final class WormBait {

    /** Lure is 5 seconds (100 ticks) of wait reduction per level. */
    public static final int LURE_LEVEL_TICKS = 100;
    public static final int MAX_LURE_TICKS = 3 * LURE_LEVEL_TICKS;

    private WormBait() {
    }

    public static int lureSpeed(int enchantLure, boolean worm) {
        if (!worm || enchantLure >= MAX_LURE_TICKS) {
            return enchantLure;
        }
        return Math.min(enchantLure + LURE_LEVEL_TICKS, MAX_LURE_TICKS);
    }
}
