package dev.peckandperch.mixin;

import dev.peckandperch.coop.CoopDoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Portinhola §5: the coop door's path type depends on the mob. Every walk/fly/swim evaluator reads block path
 * types through here, and the context knows its mob. The level-wide {@code PathTypeCache} is keyed by position
 * only: it holds a door's mob-free type, BLOCKED (a full, non-pathfindable block), and the answer per mob is
 * worked out after it. NeoForge's {@code getBlockPathType} is always called with a null mob in 26.4.1, so this
 * one mixin serves the three loaders.
 */
@Mixin(PathfindingContext.class)
abstract class PathfindingContextMixin {

    @Unique
    private Mob peckandperch$mob;

    @Shadow
    public abstract BlockState getBlockState(BlockPos pos);

    @Inject(method = "<init>", at = @At("TAIL"))
    private void peckandperch$keepMob(CollisionGetter level, Mob mob, CallbackInfo ci) {
        this.peckandperch$mob = mob;
    }

    // RETURN, and only for BLOCKED: the hot path (open ground, cached) pays nothing extra
    @Inject(method = "getPathTypeFromState", at = @At("RETURN"), cancellable = true)
    private void peckandperch$coopDoor(int x, int y, int z, CallbackInfoReturnable<PathType> cir) {
        if (cir.getReturnValue() != PathType.BLOCKED) {
            return;
        }
        BlockState state = getBlockState(new BlockPos(x, y, z));
        if (state.getBlock() instanceof CoopDoorBlock) {
            cir.setReturnValue(CoopDoorBlock.passes(this.peckandperch$mob, state) ? PathType.OPEN : PathType.BLOCKED);
        }
    }
}
