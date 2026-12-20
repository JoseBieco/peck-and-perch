package dev.peckandperch.nest;

/** Extras §3.3: an infertile egg left in a nest for three game days turns rotten. */
public final class EggRot {

    public static final int ROT_TICKS = 72000;

    private EggRot() {
    }

    public static boolean shouldRot(boolean fertile, long laidAt, long now) {
        return !fertile && now - laidAt >= ROT_TICKS;
    }
}
