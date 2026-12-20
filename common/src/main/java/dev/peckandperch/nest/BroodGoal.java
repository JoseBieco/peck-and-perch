package dev.peckandperch.nest;

import dev.peckandperch.coop.FeederRules;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.registry.ModPoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

/**
 * Spec §4 "Choco": a hen claims a nest with 3+ fertile eggs within 8 blocks and sits on it,
 * leaving every ~2400 ticks for a short break (eating, wandering) before coming back.
 */
public class BroodGoal extends Goal {

    static final int SEARCH_INTERVAL = 100;
    static final int SIT_TICKS = 2400;
    static final int SIT_JITTER = 200;
    private static final double SEAT_REACH_SQR = 1.5 * 1.5;

    private final Chicken hen;
    private @Nullable BlockPos nest;
    private int cooldown;
    private int sitTicks;
    private int sitLimit;

    public BroodGoal(Chicken hen) {
        this.hen = hen;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (--cooldown > 0) {
            return false;
        }
        cooldown = SEARCH_INTERVAL;
        if (hen.isBaby() || ((RoosterChicken) hen).peckandperch$isRooster()
                || !((NestingChicken) hen).peckandperch$getPendingEgg().isEmpty()) {
            return false;
        }
        nest = findNest((ServerLevel) hen.level());
        return nest != null;
    }

    @Override
    public void start() {
        if (nest != null && hen.level().getBlockEntity(nest) instanceof NestBlockEntity nestEntity) {
            nestEntity.tryClaim(hen);
        }
        sitTicks = 0;
        sitLimit = SIT_TICKS - SIT_JITTER + hen.getRandom().nextInt(2 * SIT_JITTER + 1);
    }

    @Override
    public boolean canContinueToUse() {
        return nest != null && sitTicks < sitLimit
                && hen.level().getBlockEntity(nest) instanceof NestBlockEntity nestEntity
                && nestEntity.isOwnedBy(hen) && nestEntity.fertileCount() > 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (nest == null) {
            return;
        }
        Vec3 seat = Vec3.atBottomCenterOf(nest).add(0, NestBlock.HEIGHT, 0);
        if (hen.position().subtract(seat).horizontalDistanceSqr() > SEAT_REACH_SQR) {
            ((RoosterChicken) hen).peckandperch$setBroody(false);
            if (hen.getNavigation().isDone()) {
                hen.getNavigation().moveTo(seat.x, seat.y, seat.z, 1.0);
            }
            return;
        }
        hen.getNavigation().stop();
        // the pathfinder stops next to a half-height block, so the hen hops onto the seat
        if (hen.position().distanceToSqr(seat) > 0.01) {
            hen.snapTo(seat.x, seat.y, seat.z, hen.getYRot(), hen.getXRot());
        }
        ((RoosterChicken) hen).peckandperch$setBroody(true);
        sitTicks++;
    }

    @Override
    public void stop() {
        ((RoosterChicken) hen).peckandperch$setBroody(false);
        hen.getNavigation().stop();
        // a break stays under the nest's grace period so the eggs do not start cooling
        cooldown = sitTicks >= sitLimit ? SEARCH_INTERVAL + hen.getRandom().nextInt(BroodingMachine.BREAK_GRACE_TICKS / 2 - 20) : SEARCH_INTERVAL;
        if (sitTicks >= sitLimit && feederNearNest()) {
            cooldown = FeederRules.BROODY_BREAK_NEAR_FEEDER; // extras §4.2: food close by, a quicker meal
        }
    }

    private boolean feederNearNest() {
        return nest != null && hen.level() instanceof ServerLevel level && level.getPoiManager()
                .getInRange(type -> type.is(ModPoiTypes.FEEDER), nest, (int) FeederRules.CHICK_RADIUS, PoiManager.Occupancy.ANY)
                .findAny().isPresent();
    }

    private @Nullable BlockPos findNest(ServerLevel level) {
        return level.getPoiManager()
                .getInRange(type -> type.is(ModPoiTypes.NEST), hen.blockPosition(), NestLaying.SEARCH_RADIUS, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(pos -> level.getBlockEntity(pos) instanceof NestBlockEntity n && wantsToBrood(n))
                .min(Comparator.comparingDouble(pos -> pos.distSqr(hen.blockPosition())))
                .orElse(null);
    }

    private boolean wantsToBrood(NestBlockEntity nest) {
        return nest.isOwnedBy(hen) ? nest.fertileCount() > 0 : nest.isUnclaimed() && nest.fertileCount() >= BroodingMachine.MIN_FERTILE;
    }
}
