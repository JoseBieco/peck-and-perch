package dev.peckandperch.mixin.client;

import dev.peckandperch.client.RoosterRenderState;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChickenRenderState.class)
public abstract class ChickenRenderStateMixin implements RoosterRenderState {

    @Unique
    private boolean peckandperch$rooster;

    @Override
    public boolean peckandperch$isRooster() {
        return peckandperch$rooster;
    }

    @Override
    public void peckandperch$setRooster(boolean rooster) {
        peckandperch$rooster = rooster;
    }
}
