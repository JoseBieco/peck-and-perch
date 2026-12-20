package dev.peckandperch.nest;

/** Spec §4 "Choco": IDLE → BROODY → (COOLING ↔ BROODY) → hatch or spoil. Pure, ticked by the nest. */
public final class BroodingMachine {

    public static final int HATCH_TICKS = 48000;
    public static final int CRACK_STAGES = 3;
    public static final int SPOIL_TICKS = 24000;
    public static final int BREAK_GRACE_TICKS = 200;
    public static final int MIN_FERTILE = 3;

    public enum Event { NONE, HATCH, SPOIL }

    private BroodState state;
    private int progress;
    /** Ticks without the hen: the grace counter while BROODY, the spoil counter while COOLING. */
    private int absentTicks;

    public BroodingMachine() {
        this(BroodState.IDLE, 0, 0);
    }

    public BroodingMachine(BroodState state, int progress, int absentTicks) {
        this.state = state;
        this.progress = progress;
        this.absentTicks = absentTicks;
    }

    /** How cracked the eggs look in the nest: 0 until a quarter of the hatch time, then 1, 2 and 3. */
    public static int crackStage(int progress) {
        return Math.min(CRACK_STAGES, progress * (CRACK_STAGES + 1) / HATCH_TICKS);
    }

    public BroodState state() {
        return state;
    }

    public int progress() {
        return progress;
    }

    public int absentTicks() {
        return absentTicks;
    }

    public Event tick(boolean henSitting, int fertileEggs) {
        if (fertileEggs == 0) {
            reset();
            return Event.NONE;
        }
        switch (state) {
            case IDLE, COOLING -> {
                if (henSitting && fertileEggs >= MIN_FERTILE) {
                    state = BroodState.BROODY;
                    absentTicks = 0;
                    return sit();
                }
                if (state == BroodState.COOLING && ++absentTicks >= SPOIL_TICKS) {
                    reset();
                    return Event.SPOIL;
                }
            }
            case BROODY -> {
                if (henSitting) {
                    absentTicks = 0;
                    return sit();
                }
                if (++absentTicks > BREAK_GRACE_TICKS) {
                    state = BroodState.COOLING;
                    absentTicks = 0;
                }
            }
        }
        return Event.NONE;
    }

    private Event sit() {
        if (++progress >= HATCH_TICKS) {
            reset();
            return Event.HATCH;
        }
        return Event.NONE;
    }

    private void reset() {
        state = BroodState.IDLE;
        progress = 0;
        absentTicks = 0;
    }
}
