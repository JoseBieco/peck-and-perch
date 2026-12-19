package dev.peckandperch.mixin;

import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** GameTest access to the hook's private fishing state. */
@Mixin(FishingHook.class)
public interface FishingHookAccessor {

    @Accessor("lureSpeed")
    int peckandperch$getLureSpeed();

    @Accessor("nibble")
    void peckandperch$setNibble(int nibble);
}
