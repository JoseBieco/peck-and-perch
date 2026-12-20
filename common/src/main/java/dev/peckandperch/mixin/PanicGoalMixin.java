package dev.peckandperch.mixin;

import dev.peckandperch.chicken.AlarmChicken;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Extras §3.2: the vanilla panic goal also runs for a chicken that heard the alarm. */
@Mixin(PanicGoal.class)
abstract class PanicGoalMixin {

    @Shadow
    @Final
    protected PathfinderMob mob;

    @Inject(method = "shouldPanic", at = @At("HEAD"), cancellable = true)
    private void peckandperch$alarmed(CallbackInfoReturnable<Boolean> cir) {
        if (mob instanceof AlarmChicken chicken && chicken.peckandperch$isAlarmed()) {
            cir.setReturnValue(true);
        }
    }
}
