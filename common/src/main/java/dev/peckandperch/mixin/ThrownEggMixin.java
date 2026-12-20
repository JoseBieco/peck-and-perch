package dev.peckandperch.mixin;

import dev.peckandperch.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extras §3.3: a rotten egg is a vanilla thrown egg that bursts into nausea instead of maybe hatching. */
@Mixin(ThrownEgg.class)
abstract class ThrownEggMixin {

    private static final float CLOUD_RADIUS = 2.5F;
    private static final int CLOUD_TICKS = 120;

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void peckandperch$rottenBurst(HitResult hit, CallbackInfo ci) {
        ThrownEgg egg = (ThrownEgg) (Object) this;
        if (!egg.getItem().is(ModItems.ROTTEN_EGG.get())) {
            return;
        }
        ci.cancel(); // no chick, no hit on the entity
        if (egg.level().isClientSide()) {
            return;
        }
        AreaEffectCloud cloud = new AreaEffectCloud(egg.level(), egg.getX(), egg.getY(), egg.getZ());
        if (egg.getOwner() instanceof LivingEntity owner) {
            cloud.setOwner(owner);
        }
        cloud.setRadius(CLOUD_RADIUS);
        cloud.setDuration(CLOUD_TICKS);
        cloud.addEffect(new MobEffectInstance(MobEffects.NAUSEA, CLOUD_TICKS));
        egg.level().addFreshEntity(cloud);
        egg.level().broadcastEntityEvent(egg, (byte) 3); // vanilla break particles, from the rotten egg's own model
        egg.discard();
    }
}
