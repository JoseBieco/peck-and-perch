package dev.peckandperch.mixin.client;

import dev.peckandperch.client.RoosterRenderState;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.world.entity.AnimationState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChickenRenderState.class)
public abstract class ChickenRenderStateMixin implements RoosterRenderState {

    @Unique
    private boolean peckandperch$rooster;
    @Unique
    private final AnimationState peckandperch$peck = new AnimationState();
    @Unique
    private final AnimationState peckandperch$sit = new AnimationState();

    @Override
    public AnimationState peckandperch$sitAnimation() {
        return peckandperch$sit;
    }

    @Unique
    private final AnimationState peckandperch$crow = new AnimationState();

    @Override
    public AnimationState peckandperch$crowAnimation() {
        return peckandperch$crow;
    }

    @Override
    public AnimationState peckandperch$peckAnimation() {
        return peckandperch$peck;
    }

    @Override
    public boolean peckandperch$isRooster() {
        return peckandperch$rooster;
    }

    @Override
    public void peckandperch$setRooster(boolean rooster) {
        peckandperch$rooster = rooster;
    }
}
