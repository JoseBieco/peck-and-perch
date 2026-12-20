package dev.peckandperch.mixin.client;

import dev.peckandperch.Constants;
import dev.peckandperch.chicken.ChickenFlag;
import dev.peckandperch.client.RoosterModel;
import dev.peckandperch.client.RoosterRenderState;
import dev.peckandperch.forage.ForagingChicken;
import net.minecraft.world.entity.AnimationState;
import dev.peckandperch.platform.Services;
import net.minecraft.client.model.animal.chicken.ChickenModel;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.chicken.Chicken;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Spec §8: adult roosters render with RoosterModel and the rooster texture of their variant. */
@Mixin(ChickenRenderer.class)
public abstract class ChickenRendererMixin extends MobRenderer<Chicken, ChickenRenderState, ChickenModel> {

    @Unique
    private static final Identifier PECKANDPERCH$TEMPERATE = Constants.id("textures/entity/rooster/rooster_temperate.png");
    @Unique
    private static final Identifier PECKANDPERCH$WARM = Constants.id("textures/entity/rooster/rooster_warm.png");
    @Unique
    private static final Identifier PECKANDPERCH$COLD = Constants.id("textures/entity/rooster/rooster_cold.png");

    // shortcut: baked from code instead of a registered model layer, so resource packs cannot reshape it; register a layer per loader if that is wanted
    @Unique
    private final RoosterModel peckandperch$roosterModel = new RoosterModel(RoosterModel.createBodyLayer().bakeRoot());

    protected ChickenRendererMixin(EntityRendererProvider.Context context, ChickenModel model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/chicken/Chicken;Lnet/minecraft/client/renderer/entity/state/ChickenRenderState;F)V", at = @At("TAIL"))
    private void peckandperch$extractRooster(Chicken chicken, ChickenRenderState state, float partialTicks, CallbackInfo ci) {
        ((RoosterRenderState) state).peckandperch$setRooster(!chicken.isBaby() && Services.PLATFORM.getChickenFlag(chicken, ChickenFlag.ROOSTER));
        ((RoosterRenderState) state).peckandperch$peckAnimation().copyFrom(((ForagingChicken) chicken).peckandperch$peckAnimation());
        AnimationState sit = ((ForagingChicken) chicken).peckandperch$sitAnimation();
        sit.animateWhen(Services.PLATFORM.getChickenFlag(chicken, ChickenFlag.BROODY) || Services.PLATFORM.getChickenFlag(chicken, ChickenFlag.PERCHED), chicken.tickCount);
        ((RoosterRenderState) state).peckandperch$sitAnimation().copyFrom(sit);
        ((RoosterRenderState) state).peckandperch$crowAnimation().copyFrom(((ForagingChicken) chicken).peckandperch$crowAnimation());
    }

    /** Runs after vanilla picked the variant model, right before drawing. */
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ChickenRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/MobRenderer;submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private void peckandperch$useRoosterModel(ChickenRenderState state, com.mojang.blaze3d.vertex.PoseStack poseStack,
                                              net.minecraft.client.renderer.SubmitNodeCollector collector,
                                              net.minecraft.client.renderer.state.level.CameraRenderState camera, CallbackInfo ci) {
        if (((RoosterRenderState) state).peckandperch$isRooster()) {
            model = peckandperch$roosterModel;
        }
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/ChickenRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
    private void peckandperch$roosterTexture(ChickenRenderState state, CallbackInfoReturnable<Identifier> cir) {
        if (((RoosterRenderState) state).peckandperch$isRooster() && state.variant != null) {
            String asset = state.variant.modelAndTexture().asset().id().getPath();
            cir.setReturnValue(asset.endsWith("_warm") ? PECKANDPERCH$WARM : asset.endsWith("_cold") ? PECKANDPERCH$COLD : PECKANDPERCH$TEMPERATE);
        }
    }
}
