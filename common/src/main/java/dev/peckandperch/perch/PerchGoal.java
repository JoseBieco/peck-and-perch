package dev.peckandperch.perch;

import dev.peckandperch.Constants;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.nest.NestingChicken;
import dev.peckandperch.registry.ModBlocks;
import dev.peckandperch.registry.ModPoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Spec §7: from dusk to dawn an adult chicken takes a free seat on a perch (POI, 16 blocks),
 * or else stands on top of a {@code #perchable} block (8 blocks), and stays there until morning.
 */
public class PerchGoal extends Goal {

    public static final TagKey<Block> PERCHABLE = TagKey.create(Registries.BLOCK, Constants.id("perchable"));
    static final int SEARCH_INTERVAL = 100;
    static final int POI_RADIUS = 16;
    static final int BLOCK_RADIUS = 8;
    private static final int BLOCK_HEIGHT = 4;
    private static final int PATH_CHECKS = 3;
    private static final int GIVE_UP_TICKS = 600;
    private static final double SEAT_REACH_SQR = 1.5 * 1.5;
    // well under the 0.3 between seats, which far from the origin is not exactly 0.3
    private static final double SEAT_TAKEN = 0.15;
    private static final double CLAIM_SEARCH = POI_RADIUS + BLOCK_RADIUS;

    private final Chicken chicken;
    private @Nullable BlockPos perch;
    private @Nullable Vec3 seat;
    private boolean holdsTicket;
    private boolean seated;
    private int cooldown;
    private int walkTicks;

    public PerchGoal(Chicken chicken) {
        this.chicken = chicken;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (--cooldown > 0) {
            return false;
        }
        cooldown = SEARCH_INTERVAL;
        return wantsToPerch() && find((ServerLevel) chicken.level());
    }

    @Override
    public void start() {
        seated = false;
        walkTicks = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return perch != null && seat != null && wantsToPerch() && stillThere()
                // pushed off the seat
                && !(seated && chicken.position().distanceToSqr(seat) > 0.25)
                && walkTicks < GIVE_UP_TICKS;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (seat == null) {
            return;
        }
        if (!seated && chicken.position().subtract(seat).horizontalDistanceSqr() > SEAT_REACH_SQR) {
            walkTicks++;
            // the seat is inside a block nobody can walk into: head for a spot next to it
            if (chicken.getNavigation().isDone() && perch != null) {
                chicken.getNavigation().moveTo(chicken.getNavigation().createPath(perch, 1), 1.0);
            }
            return;
        }
        chicken.getNavigation().stop();
        // the pathfinder cannot climb onto a fence or the bar, so the chicken hops up, as on the nest
        if (chicken.position().distanceToSqr(seat) > 0.01) {
            chicken.snapTo(seat.x, seat.y, seat.z, chicken.getYRot(), chicken.getXRot());
        }
        chicken.setDeltaMovement(0, Math.min(0, chicken.getDeltaMovement().y), 0);
        seated = true;
        ((RoosterChicken) chicken).peckandperch$setPerched(true);
    }

    @Override
    public void stop() {
        ((RoosterChicken) chicken).peckandperch$setPerched(false);
        release();
        seated = false;
    }

    /** Gives the perch ticket back; also called when the chicken is removed while perched. */
    public void release() {
        if (holdsTicket && perch != null && chicken.level() instanceof ServerLevel level
                && level.getPoiManager().exists(perch, type -> type.is(ModPoiTypes.PERCH))) {
            level.getPoiManager().release(perch);
        }
        holdsTicket = false;
        perch = null;
        seat = null;
    }

    private boolean wantsToPerch() {
        return !chicken.isBaby() && chicken.level().isDarkOutside()
                && !((RoosterChicken) chicken).peckandperch$isBroody()
                && ((NestingChicken) chicken).peckandperch$getPendingEgg().isEmpty();
    }

    private boolean stillThere() {
        BlockState state = chicken.level().getBlockState(perch);
        return holdsTicket ? state.is(ModBlocks.PERCH.get()) : state.is(PERCHABLE);
    }

    private boolean find(ServerLevel level) {
        BlockPos from = chicken.blockPosition();
        BlockPos taken = level.getPoiManager().take(type -> type.is(ModPoiTypes.PERCH),
                (type, pos) -> freePerchSeat(level, pos) != null, from, POI_RADIUS).orElse(null);
        if (taken != null) {
            perch = taken;
            seat = freePerchSeat(level, taken);
            holdsTicket = true;
            if (seat == null) {
                release();
                return false;
            }
            return true;
        }
        return findPerchableTop(level, from);
    }

    private @Nullable Vec3 freePerchSeat(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.PERCH.get())) {
            return null;
        }
        for (int i = 0; i < PerchSeats.COUNT; i++) {
            Vec3 candidate = PerchBlock.seat(state, pos, i);
            if (isFree(level, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    // shortcut: scans blocks because fences and walls cannot be POIs; only runs at night, every 100 ticks, without a free perch
    private boolean findPerchableTop(ServerLevel level, BlockPos from) {
        List<BlockPos> candidates = StreamSupport.stream(BlockPos.betweenClosed(
                        from.offset(-BLOCK_RADIUS, -BLOCK_HEIGHT, -BLOCK_RADIUS), from.offset(BLOCK_RADIUS, BLOCK_HEIGHT, BLOCK_RADIUS)).spliterator(), false)
                .filter(pos -> {
                    BlockState state = level.getBlockState(pos);
                    return state.is(PERCHABLE) && !state.is(ModBlocks.PERCH.get());
                })
                .map(BlockPos::immutable)
                .sorted(Comparator.comparingDouble(pos -> pos.distSqr(from)))
                .toList();
        int pathChecks = 0;
        for (BlockPos pos : candidates) {
            Vec3 top = topOf(level, pos);
            if (top == null || !isFree(level, top)) {
                continue;
            }
            if (pathChecks++ >= PATH_CHECKS) {
                return false;
            }
            if (canGetNextTo(top)) {
                perch = pos;
                seat = top;
                holdsTicket = false;
                return true;
            }
        }
        return false;
    }

    // a fence or wall is not walkable, so the path never "reaches" it: close enough to hop up is enough
    private boolean canGetNextTo(Vec3 top) {
        if (chicken.position().subtract(top).horizontalDistanceSqr() <= SEAT_REACH_SQR) {
            return true;
        }
        Path path = chicken.getNavigation().createPath(BlockPos.containing(top.x, top.y - 0.5, top.z), 1);
        return path != null && path.getEndNode() != null
                && path.getEndNode().asVec3().add(0.5, 0, 0.5).subtract(top).horizontalDistanceSqr() <= SEAT_REACH_SQR;
    }

    private static @Nullable Vec3 topOf(ServerLevel level, BlockPos pos) {
        var shape = level.getBlockState(pos).getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            return null;
        }
        double top = shape.max(Direction.Axis.Y);
        // room for a chicken (0.7 tall) standing on top
        int rows = (int) Math.ceil(top + 0.7) - 1;
        for (int dy = 1; dy <= rows; dy++) {
            BlockPos above = pos.above(dy);
            if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                return null;
            }
        }
        return new Vec3(pos.getX() + 0.5, pos.getY() + top, pos.getZ() + 0.5);
    }

    /** The seat this chicken is heading to or sitting on, or null. */
    public @Nullable Vec3 claimedSeat() {
        return seat;
    }

    // seats are claimed when chosen, so two chickens walking over do not pick the same one
    private boolean isFree(ServerLevel level, Vec3 seatPos) {
        return level.getEntitiesOfClass(Chicken.class, AABB.ofSize(seatPos, CLAIM_SEARCH * 2, CLAIM_SEARCH * 2, CLAIM_SEARCH * 2), other -> {
            if (other == chicken) {
                return false;
            }
            PerchGoal goal = ((PerchingChicken) other).peckandperch$perchGoal();
            Vec3 claimed = goal == null ? null : goal.claimedSeat();
            return claimed != null && claimed.distanceToSqr(seatPos) < SEAT_TAKEN * SEAT_TAKEN;
        }).isEmpty();
    }
}
