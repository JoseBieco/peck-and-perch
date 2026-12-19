package dev.peckandperch.mixin;

import dev.peckandperch.registry.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Spec §3: one off-hand worm is used up per fish actually caught. */
@Mixin(FishingHook.class)
public abstract class FishingHookMixin {

    @Shadow
    private int nibble;
    @Shadow
    private @Nullable Entity hookedIn;

    @Shadow
    public abstract @Nullable Player getPlayerOwner();

    @Shadow
    private boolean shouldStopFishing(Player owner) {
        throw new AssertionError();
    }

    // at HEAD, not RETURN: NeoForge/Forge patch the return value through their fishing events
    @Inject(method = "retrieve", at = @At("HEAD"))
    private void peckandperch$useWorm(ItemStack rod, CallbackInfoReturnable<Integer> cir) {
        Player owner = getPlayerOwner();
        if (owner != null && !owner.level().isClientSide() && nibble > 0 && hookedIn == null && !shouldStopFishing(owner)) {
            ItemStack offhand = owner.getOffhandItem();
            if (offhand.is(ModItems.WORM.get())) {
                offhand.consume(1, owner);
            }
        }
    }
}
