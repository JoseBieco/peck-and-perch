package dev.peckandperch.mixin;

import dev.peckandperch.coop.ChickenWireBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Extras §4.3: fences reach out to chicken wire, as walls already do to anything bar-like. */
@Mixin(FenceBlock.class)
abstract class FenceBlockMixin {

    @Inject(method = "connectsTo", at = @At("HEAD"), cancellable = true)
    private void peckandperch$chickenWire(BlockState state, boolean faceSolid, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (state.getBlock() instanceof ChickenWireBlock) {
            cir.setReturnValue(true);
        }
    }
}
