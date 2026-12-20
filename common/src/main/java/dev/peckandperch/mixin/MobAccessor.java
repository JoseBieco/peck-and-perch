package dev.peckandperch.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** GameTests only: a fox that hunts the test's hen never gets to the eggs, so the tests clear its targets. */
@Mixin(Mob.class)
public interface MobAccessor {

    @Accessor("targetSelector")
    GoalSelector peckandperch$targetSelector();
}
