package dev.peckandperch.chicken;

/** Extras §3.2: a chicken that heard the alarm runs through the vanilla {@code PanicGoal} for a while. */
public interface AlarmChicken {

    boolean peckandperch$isAlarmed();

    void peckandperch$alarm(int ticks);
}
