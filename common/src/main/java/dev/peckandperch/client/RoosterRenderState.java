package dev.peckandperch.client;

/** Mixed into ChickenRenderState: whether to draw the rooster model (adult roosters only, spec §6). */
import net.minecraft.world.entity.AnimationState;

public interface RoosterRenderState {

    boolean peckandperch$isRooster();

    void peckandperch$setRooster(boolean rooster);

    /** Copy of the chicken's foraging {@code peck} animation state. */
    AnimationState peckandperch$peckAnimation();

    /** Copy of the chicken's {@code sit} animation state. */
    AnimationState peckandperch$sitAnimation();

    /** Copy of the rooster's {@code crow} animation state. */
    AnimationState peckandperch$crowAnimation();
}
