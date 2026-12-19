package dev.peckandperch.chicken;

/** Spec §2/§6: sex and brooding flags mixed into the vanilla chicken. */
public interface RoosterChicken {

    boolean peckandperch$isRooster();

    /** Also marks the sex as assigned, so it is never rolled again. */
    void peckandperch$setRooster(boolean rooster);

    boolean peckandperch$isSexAssigned();

    boolean peckandperch$isBroody();

    void peckandperch$setBroody(boolean broody);

    /** Game time when the sex was rolled: a later value is a younger chicken. */
    long peckandperch$hatched();

    /** Crows since this chicken was loaded (spec §6: once per day). */
    int peckandperch$crowCount();

    boolean peckandperch$isPerched();

    void peckandperch$setPerched(boolean perched);
}
