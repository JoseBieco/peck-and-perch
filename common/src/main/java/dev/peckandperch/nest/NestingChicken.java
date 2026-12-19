package dev.peckandperch.nest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Added to {@code Chicken} by mixin: the egg a chicken is carrying to a reserved nest. */
public interface NestingChicken {

    ItemStack peckandperch$getPendingEgg();

    @Nullable BlockPos peckandperch$getTargetNest();

    void peckandperch$setPending(ItemStack egg, @Nullable BlockPos nest);
}
