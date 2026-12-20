package dev.peckandperch.mixin;

import dev.peckandperch.registry.ModGameRules;
import dev.peckandperch.ModAdvancements;
import com.mojang.serialization.Codec;
import dev.peckandperch.chicken.ChickenFlag;
import dev.peckandperch.chicken.AlarmCall;
import dev.peckandperch.chicken.AlarmChicken;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.chicken.RoosterRivalGoal;
import dev.peckandperch.chicken.RoosterRules;
import dev.peckandperch.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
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
public abstract class ChickenMixin extends Animal implements NestingChicken, RoosterChicken, ForagingChicken, PerchingChicken, AlarmChicken {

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
    private static final String HATCHED = "peckandperch:hatched";
    @Unique
    private static final String LAST_CROW_DAY = "peckandperch:last_crow_day";
    /** Entity event the client turns into the {@code crow} animation. */
    @Unique
    private static final byte CROW_EVENT = 101;
    /** A bred hen lays within 100–200 ticks. */
    @Unique
    private static final int BRED_LAY_DELAY_MIN = 100;

    @Unique
    private boolean peckandperch$sexAssigned;
    @Unique
    private long peckandperch$hatched = -1;
    @Unique
    private long peckandperch$lastCrowDay = RoosterRules.NEVER;
    @Unique
    private int peckandperch$crowDelay = -1;
    @Unique
    private int peckandperch$crowCount;
    @Unique
    private final AnimationState peckandperch$crowAnimation = new AnimationState();
    @Unique
    private int peckandperch$forageCooldown;
    @Unique
    private int peckandperch$alarmTicks;
    @Unique
    private int peckandperch$alarmCooldown;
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

    /** Spec §6: sex is rolled once on the first server tick (new, born or pre-mod chickens); roosters and broody hens never lay. */
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void peckandperch$sexAndLaying(CallbackInfo ci) {
        if (level().isClientSide()) {
            return;
        }
        if (peckandperch$forageCooldown > 0) {
            peckandperch$forageCooldown--;
        }
        if (peckandperch$alarmTicks > 0) {
            peckandperch$alarmTicks--;
        }
        if (peckandperch$alarmCooldown > 0) {
            peckandperch$alarmCooldown--;
        } else if ((tickCount + getId()) % AlarmCall.CHECK_INTERVAL == 0 && AlarmCall.tryRaise((Chicken) (Object) this)) {
            peckandperch$alarmCooldown = AlarmCall.COOLDOWN;
        }
        if (!peckandperch$sexAssigned) {
            peckandperch$setRooster(getRandom().nextFloat() < ROOSTER_CHANCE);
        }
        if (peckandperch$hatched < 0) {
            peckandperch$hatched = level().getGameTime();
        }
        if (peckandperch$isBroody()) {
            // she sits on her nest and would drop the egg beside it; real broody hens stop laying too
            eggTime = Math.max(eggTime, 2);
        }
        if (peckandperch$isRooster()) {
            eggTime = Math.max(eggTime, 2);
            if (!isBaby() && !level().dimensionType().hasFixedTime()) {
                peckandperch$tickCrow();
            }
        }
    }

    /** Spec §6: once a day, when the day clock passes 0–200, each adult rooster crows after 0–100 ticks. */
    @Unique
    private void peckandperch$tickCrow() {
        long clock = level().getDefaultClockTime();
        if (peckandperch$crowDelay < 0) {
            if (RoosterRules.shouldCrow(clock, peckandperch$lastCrowDay)) {
                peckandperch$lastCrowDay = RoosterRules.day(clock);
                peckandperch$crowDelay = getRandom().nextInt(RoosterRules.MAX_CROW_DELAY + 1);
            }
        } else if (peckandperch$crowDelay-- == 0) {
            level().playSound(null, getX(), getY(), getZ(), ModSounds.ROOSTER_CROW.get(), SoundSource.NEUTRAL,
                    2.0F, 0.9F + getRandom().nextFloat() * 0.2F);
            level().broadcastEntityEvent(this, CROW_EVENT);
            ModAdvancements.awardNearby((ServerLevel) level(), position(), ModAdvancements.CROW_RADIUS, ModAdvancements.COCK_A_DOODLE_DOO);
            peckandperch$crowCount++;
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

    /** With {@code rooster_required} on, only a rooster and a hen mate (vanilla: any two chickens). */
    @Override
    public boolean canMate(Animal partner) {
        if (!super.canMate(partner)) {
            return false;
        }
        // only BreedGoal asks, on the server; game rules live on ServerLevel
        return !(level() instanceof ServerLevel server) || !server.getGameRules().get(ModGameRules.ROOSTER_REQUIRED.get())
                || peckandperch$isRooster() != ((RoosterChicken) partner).peckandperch$isRooster();
    }

    /** With {@code rooster_required} on, the hen lays a fertile egg soon instead of a chick appearing. */
    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
        if (!level.getGameRules().get(ModGameRules.ROOSTER_REQUIRED.get())) {
            super.spawnChildFromBreeding(level, partner);
            return;
        }
        Chicken hen = peckandperch$isRooster() ? (Chicken) partner : (Chicken) (Object) this;
        hen.eggTime = Math.min(hen.eggTime, BRED_LAY_DELAY_MIN + getRandom().nextInt(BRED_LAY_DELAY_MIN));
        // hearts, cooldown, stats and XP as vanilla, without an offspring
        finalizeSpawnChildFromBreeding(level, partner, null);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void peckandperch$addGoals(CallbackInfo ci) {
        goalSelector.addGoal(2, new BroodGoal((Chicken) (Object) this));
        goalSelector.addGoal(3, new LayInNestGoal((Chicken) (Object) this));
        peckandperch$perchGoal = new PerchGoal((Chicken) (Object) this);
        goalSelector.addGoal(4, peckandperch$perchGoal);
        goalSelector.addGoal(5, new ForageGoal((Chicken) (Object) this));
        goalSelector.addGoal(6, new FlockGoal((Chicken) (Object) this));
        goalSelector.addGoal(3, new RoosterRivalGoal((Chicken) (Object) this));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void peckandperch$save(ValueOutput output, CallbackInfo ci) {
        if (peckandperch$forageCooldown > 0) {
            output.putInt(FORAGE_COOLDOWN, peckandperch$forageCooldown);
        }
        if (peckandperch$hatched >= 0) {
            output.putLong(HATCHED, peckandperch$hatched);
        }
        if (peckandperch$lastCrowDay != RoosterRules.NEVER) {
            output.putLong(LAST_CROW_DAY, peckandperch$lastCrowDay);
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
        peckandperch$hatched = input.getLongOr(HATCHED, -1);
        peckandperch$lastCrowDay = input.getLongOr(LAST_CROW_DAY, RoosterRules.NEVER);
        peckandperch$pendingEgg = input.read(PENDING_EGG, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        peckandperch$targetNest = input.read(TARGET_NEST, BlockPos.CODEC).orElse(null);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ForageGoal.PECK_EVENT) {
            peckandperch$peckAnimation.start(tickCount);
        } else if (id == CROW_EVENT) {
            peckandperch$crowAnimation.start(tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean peckandperch$isAlarmed() {
        return peckandperch$alarmTicks > 0;
    }

    @Override
    public void peckandperch$alarm(int ticks) {
        peckandperch$alarmTicks = Math.max(peckandperch$alarmTicks, ticks);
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
    public AnimationState peckandperch$crowAnimation() {
        return peckandperch$crowAnimation;
    }

    @Override
    public long peckandperch$hatched() {
        return peckandperch$hatched;
    }

    @Override
    public int peckandperch$crowCount() {
        return peckandperch$crowCount;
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
