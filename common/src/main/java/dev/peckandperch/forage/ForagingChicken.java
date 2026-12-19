package dev.peckandperch.forage;

import net.minecraft.world.entity.AnimationState;

/** Spec §5: per-chicken foraging state mixed into the vanilla chicken. */
public interface ForagingChicken {

    int peckandperch$getForageCooldown();

    void peckandperch$setForageCooldown(int ticks);

    /** Client side: started by {@link ForageGoal#PECK_EVENT}, drives the {@code peck} animation. */
    AnimationState peckandperch$peckAnimation();

    /** Client side: runs while the chicken broods or perches, drives the {@code sit} animation. */
    AnimationState peckandperch$sitAnimation();

    /** Client side: started by the crow entity event, drives the rooster's {@code crow} animation. */
    AnimationState peckandperch$crowAnimation();
}
