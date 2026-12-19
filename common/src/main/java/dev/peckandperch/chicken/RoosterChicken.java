package dev.peckandperch.chicken;

/** Spec §2/§6: sex and brooding flags mixed into the vanilla chicken. */
public interface RoosterChicken {

    boolean peckandperch$isRooster();

    /** Also marks the sex as assigned, so it is never rolled again. */
    void peckandperch$setRooster(boolean rooster);

    boolean peckandperch$isSexAssigned();

    boolean peckandperch$isBroody();

    void peckandperch$setBroody(boolean broody);

    boolean peckandperch$isPerched();

    void peckandperch$setPerched(boolean perched);
}
