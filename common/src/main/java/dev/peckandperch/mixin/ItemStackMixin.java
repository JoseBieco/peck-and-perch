package dev.peckandperch.mixin;

import dev.peckandperch.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/** Spec §3: "Fértil" tooltip on eggs carrying the fertile component; vanilla's tooltip list is fixed. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Unique
    private static final Component PECKANDPERCH$FERTILE = Component.translatable("item.peckandperch.fertile").withStyle(ChatFormatting.GRAY);

    @Inject(method = "addDetailsToTooltip", at = @At("TAIL"))
    private void peckandperch$fertileTooltip(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player,
                                             TooltipFlag flag, Consumer<Component> builder, CallbackInfo ci) {
        if (((ItemStack) (Object) this).has(ModComponents.FERTILE.get())) {
            builder.accept(PECKANDPERCH$FERTILE);
        }
    }
}
