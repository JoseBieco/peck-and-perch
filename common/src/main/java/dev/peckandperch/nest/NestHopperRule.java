package dev.peckandperch.nest;

/** What a hopper below the nest may pull, and that nothing may be pushed in. */
public final class NestHopperRule {

    private NestHopperRule() {
    }

    public static boolean canExtract(BroodState state, boolean fertile) {
        return !fertile || state != BroodState.BROODY;
    }

    public static boolean canInsert() {
        return false;
    }
}
