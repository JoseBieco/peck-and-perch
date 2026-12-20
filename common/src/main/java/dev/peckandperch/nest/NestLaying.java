package dev.peckandperch.nest;

import dev.peckandperch.ModAdvancements;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.registry.ModComponents;
import dev.peckandperch.registry.ModGameRules;
import dev.peckandperch.registry.ModPoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Unit;
import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** Spec §4 "Postura": a laying chicken reserves a free nest nearby and carries the egg there. */
public final class NestLaying {

    public static final int SEARCH_RADIUS = 8;
    public static final int GIVE_UP_TICKS = 600;

    private NestLaying() {
    }

    /** Called for each egg the vanilla lay loot table produces; {@code false} means "drop it as vanilla does". */
    public static boolean layOrQueue(Chicken chicken, ServerLevel level, ItemStack egg) {
        NestingChicken nesting = (NestingChicken) chicken;
        if (!NestBlockEntity.isNestEgg(egg) || !nesting.peckandperch$getPendingEgg().isEmpty()) {
            return false;
        }
        Optional<BlockPos> nest = level.getPoiManager().take(
                type -> type.is(ModPoiTypes.NEST),
                (type, pos) -> hasRoom(level, pos),
                chicken.blockPosition(),
                SEARCH_RADIUS);
        nest.ifPresent(pos -> nesting.peckandperch$setPending(markFertility(chicken, level, egg.copy()), pos));
        return nest.isPresent();
    }

    /** Puts the carried egg in the nest; returns whether it fit. */
    static boolean deposit(Chicken chicken, ServerLevel level) {
        NestingChicken nesting = (NestingChicken) chicken;
        BlockPos nest = nesting.peckandperch$getTargetNest();
        boolean stored = nest != null
                && level.getBlockEntity(nest) instanceof NestBlockEntity nestEntity
                && nestEntity.addEgg(nesting.peckandperch$getPendingEgg());
        if (stored) {
            ModAdvancements.awardNearby(level, Vec3.atCenterOf(nest), ModAdvancements.NEST_RADIUS, ModAdvancements.HOME_SWEET_HOME);
            release(level, nest);
            nesting.peckandperch$setPending(ItemStack.EMPTY, null);
        }
        return stored;
    }

    /** Drops the carried egg where the chicken stands and frees the nest. */
    public static void giveUp(Chicken chicken, ServerLevel level) {
        NestingChicken nesting = (NestingChicken) chicken;
        ItemStack egg = nesting.peckandperch$getPendingEgg();
        BlockPos nest = nesting.peckandperch$getTargetNest();
        nesting.peckandperch$setPending(ItemStack.EMPTY, null);
        if (!egg.isEmpty()) {
            chicken.spawnAtLocation(level, egg);
        }
        release(level, nest);
    }

    /** Hooked into {@code Chicken#remove}: a chicken leaving for good must not keep the egg or the ticket. */
    public static void onRemoved(Chicken chicken, Entity.RemovalReason reason) {
        // unloading keeps the egg: it is saved with the chicken and the ticket stays reserved
        if (reason.shouldDestroy() && chicken.level() instanceof ServerLevel level) {
            giveUp(chicken, level);
        }
    }

    /** Spec §4: fertility is decided when the hen picks the nest. */
    private static ItemStack markFertility(Chicken hen, ServerLevel level, ItemStack egg) {
        boolean required = level.getGameRules().get(ModGameRules.ROOSTER_REQUIRED.get());
        if (Fertility.isFertile(required, !required || hasAdultRoosterNear(hen, level))) {
            egg.set(ModComponents.FERTILE.get(), Unit.INSTANCE);
        }
        return egg;
    }

    static boolean hasAdultRoosterNear(Chicken hen, ServerLevel level) {
        double range = Fertility.ROOSTER_RANGE;
        return !level.getEntitiesOfClass(Chicken.class, hen.getBoundingBox().inflate(range),
                c -> c != hen && !c.isBaby() && ((RoosterChicken) c).peckandperch$isRooster() && c.distanceToSqr(hen) <= range * range).isEmpty();
    }

    static boolean hasRoom(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof NestBlockEntity nest && !nest.isFull();
    }

    private static void release(ServerLevel level, @Nullable BlockPos nest) {
        PoiManager poi = level.getPoiManager();
        // release() throws if the POI is gone (nest broken)
        if (nest != null && poi.exists(nest, type -> type.is(ModPoiTypes.NEST))) {
            poi.release(nest);
        }
    }
}
