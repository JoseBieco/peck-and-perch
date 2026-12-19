package dev.peckandperch.nest;

/** Spec §4: an egg laid in a nest is fertile when the gamerule is off or an adult rooster is close. */
public final class Fertility {

    public static final int ROOSTER_RANGE = 16;

    private Fertility() {
    }

    public static boolean isFertile(boolean roosterRequired, boolean adultRoosterWithinRange) {
        return !roosterRequired || adultRoosterWithinRange;
    }
}
