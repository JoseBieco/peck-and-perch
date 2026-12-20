package dev.peckandperch.mixin.client;

import dev.peckandperch.client.PeckAnimation;
import dev.peckandperch.client.CrowAnimation;
import dev.peckandperch.client.RoosterModel;
import dev.peckandperch.client.RoosterRenderState;
import dev.peckandperch.client.SitAnimation;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.animal.chicken.ChickenModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Spec §8: plays {@code peck}, {@code sit} and (roosters only) {@code crow} on the vanilla adult chicken model (and RoosterModel, which extends it). */
@Mixin(AdultChickenModel.class)
public abstract class AdultChickenModelMixin extends ChickenModel {

    @Unique
    private KeyframeAnimation peckandperch$peck;
    @Unique
    private KeyframeAnimation peckandperch$sit;
    @Unique
    private @Nullable KeyframeAnimation peckandperch$crow;

    private AdultChickenModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void peckandperch$bakePeck(ModelPart root, CallbackInfo ci) {
        peckandperch$peck = PeckAnimation.PECK.bake(root);
        // only the rooster model has a tail bone to lower with the body
        peckandperch$sit = ((Object) this instanceof RoosterModel ? SitAnimation.SIT_ROOSTER : SitAnimation.SIT).bake(root);
        peckandperch$crow = (Object) this instanceof RoosterModel ? CrowAnimation.CROW.bake(root) : null;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/ChickenRenderState;)V", at = @At("TAIL"))
    private void peckandperch$applyPeck(ChickenRenderState state, CallbackInfo ci) {
        peckandperch$peck.apply(((RoosterRenderState) state).peckandperch$peckAnimation(), state.ageInTicks);
        peckandperch$sit.apply(((RoosterRenderState) state).peckandperch$sitAnimation(), state.ageInTicks);
        if (peckandperch$crow != null) {
            peckandperch$crow.apply(((RoosterRenderState) state).peckandperch$crowAnimation(), state.ageInTicks);
        }
    }
}
