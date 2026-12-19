package dev.peckandperch.mixin;

import com.mojang.serialization.Codec;
import dev.peckandperch.chicken.ChickenFlag;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.forage.ForageGoal;
import dev.peckandperch.perch.FlockGoal;
import dev.peckandperch.perch.PerchGoal;
import dev.peckandperch.perch.PerchingChicken;
import dev.peckandperch.forage.ForagingChicken;
import dev.peckandperch.nest.BroodGoal;
import dev.peckandperch.nest.LayInNestGoal;
import dev.peckandperch.nest.NestLaying;
import dev.peckandperch.nest.NestingChicken;
import dev.peckandperch.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AnimationState;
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
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(Chicken.class)
public abstract class ChickenMixin extends Animal implements NestingChicken, RoosterChicken, ForagingChicken, PerchingChicken {

    @Unique
    private static final String PENDING_EGG = "peckandperch:pending_egg";
    @Unique
    private static final String TARGET_NEST = "peckandperch:target_nest";

    @Unique
    private static final String ROOSTER = "peckandperch:rooster";
    @Unique
    private static final float ROOSTER_CHANCE = 0.25F;

    @Unique
    private static final String FORAGE_COOLDOWN = "peckandperch:forage_cooldown";

    @Unique
    private boolean peckandperch$sexAssigned;
    @Unique
    private int peckandperch$forageCooldown;
    @Unique
    private @Nullable PerchGoal peckandperch$perchGoal;
    @Unique
    private final AnimationState peckandperch$peckAnimation = new AnimationState();
    @Unique
    private final AnimationState peckandperch$sitAnimation = new AnimationState();
    @Unique
    private ItemStack peckandperch$pendingEgg = ItemStack.EMPTY;
    @Unique
    private @Nullable BlockPos peckandperch$targetNest;

    protected ChickenMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Shadow
    public int eggTime;

    /** Spec §6: sex is rolled once on the first server tick (new, born or pre-mod chickens); roosters never lay. */
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void peckandperch$sexAndLaying(CallbackInfo ci) {
        if (level().isClientSide()) {
            return;
        }
        if (peckandperch$forageCooldown > 0) {
            peckandperch$forageCooldown--;
        }
        if (!peckandperch$sexAssigned) {
            peckandperch$setRooster(getRandom().nextFloat() < ROOSTER_CHANCE);
        }
        if (peckandperch$isRooster()) {
            eggTime = Math.max(eggTime, 2);
        }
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
        goalSelector.addGoal(2, new BroodGoal((Chicken) (Object) this));
        goalSelector.addGoal(3, new LayInNestGoal((Chicken) (Object) this));
        peckandperch$perchGoal = new PerchGoal((Chicken) (Object) this);
        goalSelector.addGoal(4, peckandperch$perchGoal);
        goalSelector.addGoal(5, new ForageGoal((Chicken) (Object) this));
        goalSelector.addGoal(6, new FlockGoal((Chicken) (Object) this));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void peckandperch$save(ValueOutput output, CallbackInfo ci) {
        if (peckandperch$forageCooldown > 0) {
            output.putInt(FORAGE_COOLDOWN, peckandperch$forageCooldown);
        }
        if (peckandperch$sexAssigned) {
            output.store(ROOSTER, Codec.BOOL, peckandperch$isRooster());
        }
        if (!peckandperch$pendingEgg.isEmpty() && peckandperch$targetNest != null) {
            output.store(PENDING_EGG, ItemStack.CODEC, peckandperch$pendingEgg);
            output.store(TARGET_NEST, BlockPos.CODEC, peckandperch$targetNest);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void peckandperch$load(ValueInput input, CallbackInfo ci) {
        input.read(ROOSTER, Codec.BOOL).ifPresent(this::peckandperch$setRooster);
        peckandperch$forageCooldown = input.getIntOr(FORAGE_COOLDOWN, 0);
        peckandperch$pendingEgg = input.read(PENDING_EGG, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        peckandperch$targetNest = input.read(TARGET_NEST, BlockPos.CODEC).orElse(null);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ForageGoal.PECK_EVENT) {
            peckandperch$peckAnimation.start(tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public int peckandperch$getForageCooldown() {
        return peckandperch$forageCooldown;
    }

    @Override
    public void peckandperch$setForageCooldown(int ticks) {
        peckandperch$forageCooldown = ticks;
    }

    @Override
    public AnimationState peckandperch$peckAnimation() {
        return peckandperch$peckAnimation;
    }

    @Override
    public AnimationState peckandperch$sitAnimation() {
        return peckandperch$sitAnimation;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        NestLaying.onRemoved((Chicken) (Object) this, reason);
        // the POI keeps (and saves) its ticket count, so a perched chicken that dies or unloads gives its seat back
        if (peckandperch$perchGoal != null) {
            peckandperch$perchGoal.release();
        }
        super.remove(reason);
    }

    @Override
    public @Nullable PerchGoal peckandperch$perchGoal() {
        return peckandperch$perchGoal;
    }

    /** Spec §7: foxes and ocelots do not target a perched chicken. */
    @Override
    public boolean canBeSeenAsEnemy() {
        return !peckandperch$isPerched() && super.canBeSeenAsEnemy();
    }

    @Override
    public boolean peckandperch$isPerched() {
        return Services.PLATFORM.getChickenFlag((Chicken) (Object) this, ChickenFlag.PERCHED);
    }

    @Override
    public void peckandperch$setPerched(boolean perched) {
        Services.PLATFORM.setChickenFlag((Chicken) (Object) this, ChickenFlag.PERCHED, perched);
    }

    @Override
    public boolean peckandperch$isRooster() {
        return Services.PLATFORM.getChickenFlag((Chicken) (Object) this, ChickenFlag.ROOSTER);
    }

    @Override
    public void peckandperch$setRooster(boolean rooster) {
        peckandperch$sexAssigned = true;
        Services.PLATFORM.setChickenFlag((Chicken) (Object) this, ChickenFlag.ROOSTER, rooster);
    }

    @Override
    public boolean peckandperch$isSexAssigned() {
        return peckandperch$sexAssigned;
    }

    @Override
    public boolean peckandperch$isBroody() {
        return Services.PLATFORM.getChickenFlag((Chicken) (Object) this, ChickenFlag.BROODY);
    }

    @Override
    public void peckandperch$setBroody(boolean broody) {
        Services.PLATFORM.setChickenFlag((Chicken) (Object) this, ChickenFlag.BROODY, broody);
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
