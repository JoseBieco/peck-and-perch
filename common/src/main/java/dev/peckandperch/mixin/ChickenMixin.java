package dev.peckandperch.mixin;

import dev.peckandperch.nest.LayInNestGoal;
import dev.peckandperch.nest.NestLaying;
import dev.peckandperch.nest.NestingChicken;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(Chicken.class)
public abstract class ChickenMixin extends Animal implements NestingChicken {

    @Unique
    private static final String PENDING_EGG = "peckandperch:pending_egg";
    @Unique
    private static final String TARGET_NEST = "peckandperch:target_nest";

    @Unique
    private ItemStack peckandperch$pendingEgg = ItemStack.EMPTY;
    @Unique
    private @Nullable BlockPos peckandperch$targetNest;

    protected ChickenMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    /** Eggs from the vanilla lay loot table go to a nest when one is free; the lay timer is untouched. */
    @ModifyArg(method = "aiStep", index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/chicken/Chicken;dropFromGiftLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Ljava/util/function/BiConsumer;)Z"))
    private BiConsumer<ServerLevel, ItemStack> peckandperch$layInNest(BiConsumer<ServerLevel, ItemStack> drop) {
        Chicken self = (Chicken) (Object) this;
        return (level, egg) -> {
            if (!NestLaying.layOrQueue(self, level, egg)) {
                drop.accept(level, egg);
            }
        };
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void peckandperch$addGoals(CallbackInfo ci) {
        goalSelector.addGoal(3, new LayInNestGoal((Chicken) (Object) this));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void peckandperch$save(ValueOutput output, CallbackInfo ci) {
        if (!peckandperch$pendingEgg.isEmpty() && peckandperch$targetNest != null) {
            output.store(PENDING_EGG, ItemStack.CODEC, peckandperch$pendingEgg);
            output.store(TARGET_NEST, BlockPos.CODEC, peckandperch$targetNest);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void peckandperch$load(ValueInput input, CallbackInfo ci) {
        peckandperch$pendingEgg = input.read(PENDING_EGG, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        peckandperch$targetNest = input.read(TARGET_NEST, BlockPos.CODEC).orElse(null);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        NestLaying.onRemoved((Chicken) (Object) this, reason);
        super.remove(reason);
    }

    @Override
    public ItemStack peckandperch$getPendingEgg() {
        return peckandperch$pendingEgg;
    }

    @Override
    public @Nullable BlockPos peckandperch$getTargetNest() {
        return peckandperch$targetNest;
    }

    @Override
    public void peckandperch$setPending(ItemStack egg, @Nullable BlockPos nest) {
        peckandperch$pendingEgg = egg;
        peckandperch$targetNest = nest;
    }
}
