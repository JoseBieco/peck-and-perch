package dev.peckandperch.forage;

import java.util.function.IntUnaryOperator;

/** Spec §5 numbers for foraging. */
public final class Foraging {

    /** One in this many goal evaluations starts a foraging round. */
    public static final int START_CHANCE = 400;
    public static final int DURATION_TICKS = 40;
    public static final int COOLDOWN_MIN = 6000;
    public static final int COOLDOWN_MAX = 12000;
    /** One in this many rounds on grass_block wears it to coarse_dirt. */
    public static final int WEAR_CHANCE = 20;

    private Foraging() {
    }

    /** {@code nextInt(bound)} returns 0..bound-1, e.g. {@code random::nextInt}. */
    public static int cooldown(IntUnaryOperator nextInt) {
        return COOLDOWN_MIN + nextInt.applyAsInt(COOLDOWN_MAX - COOLDOWN_MIN + 1);
    }
}
