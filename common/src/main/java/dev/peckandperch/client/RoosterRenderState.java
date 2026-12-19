package dev.peckandperch.client;

/** Mixed into ChickenRenderState: whether to draw the rooster model (adult roosters only, spec §6). */
public interface RoosterRenderState {

    boolean peckandperch$isRooster();

    void peckandperch$setRooster(boolean rooster);
}
