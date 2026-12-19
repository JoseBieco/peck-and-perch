package dev.peckandperch.mixin;

import dev.peckandperch.forage.WormBait;
import dev.peckandperch.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Spec §3: a worm in the off hand counts as one more Lure level when casting. */
@Mixin(FishingRodItem.class)
public abstract class FishingRodItemMixin {

    @ModifyArg(method = "use", index = 3, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/FishingHook;<init>(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;II)V"))
    private int peckandperch$wormLure(Player player, Level level, int luck, int lureSpeed) {
        return WormBait.lureSpeed(lureSpeed, player.getOffhandItem().is(ModItems.WORM.get()));
    }
}
