package dev.peckandperch.gametest;

import dev.peckandperch.coop.CoopDoorBlock;
import dev.peckandperch.coop.CoopDoorRules;
import dev.peckandperch.coop.CoopSnapshot;
import dev.peckandperch.coop.CoopSurvey;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.Vec3;

/**
 * Portinhola §8. Pathfinding: a 2-high stone pen on the east side with a coop door in its west wall; the mob
 * outside is sent, every tick, to the middle of the pen. Own environment: the chickens here would show up in
 * {@code coop_survey_counts}' 24-block survey. The clock test has one too: it moves the world's time.
 */
final class CoopDoorGameTests {

    private static final BlockPos DOOR = new BlockPos(5, 1, 5);
    private static final BlockPos START = new BlockPos(2, 1, 5);
    private static final BlockPos INSIDE = new BlockPos(8, 1, 5);

    private CoopDoorGameTests() {
    }

    private static void pen(GameTestHelper helper, boolean open) {
        for (int y = 1; y <= 2; y++) {
            for (int i = 2; i <= 8; i++) {
                helper.setBlock(new BlockPos(5, y, i), Blocks.STONE);
                helper.setBlock(new BlockPos(10, y, i), Blocks.STONE);
            }
            for (int x = 5; x <= 10; x++) {
                helper.setBlock(new BlockPos(x, y, 2), Blocks.STONE);
                helper.setBlock(new BlockPos(x, y, 8), Blocks.STONE);
            }
        }
        // by day only a manual close keeps the door shut: the clock reopens it on its first tick
        helper.setBlock(DOOR, ModBlocks.COOP_DOOR.get().defaultBlockState().setValue(CoopDoorBlock.FACING, Direction.WEST).setValue(CoopDoorBlock.OPEN, open)
                .setValue(CoopDoorBlock.MANUAL, !open));
    }

    private static <T extends Mob> T walker(GameTestHelper helper, EntityType<T> type) {
        T mob = helper.spawnWithNoFreeWill(type, START);
        BlockPos target = helper.absolutePos(INSIDE);
        helper.onEachTick(() -> {
            if (mob.getNavigation().isDone()) {
                mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
            }
        });
        return mob;
    }

    // absolute coordinates: relativePos does not undo the test's rotation
    private static boolean inPen(GameTestHelper helper, Mob mob) {
        return BoundingBox.fromCorners(helper.absolutePos(new BlockPos(6, 1, 3)), helper.absolutePos(new BlockPos(9, 2, 7)))
                .isInside(mob.blockPosition());
    }

    private static void stayOut(String name, EntityType<? extends Mob> type, boolean open) {
        ModGameTests.test(name, helper -> {
            pen(helper, open);
            Mob mob = walker(helper, type);
            Vec3[] seen = new Vec3[1];
            helper.startSequence()
                    .thenIdle(100)
                    .thenExecute(() -> seen[0] = mob.position())
                    .thenExecuteFor(100, () -> helper.assertFalse(inPen(helper, mob), type + " got into the pen"))
                    // spec §8: not pushing at the door forever either
                    .thenExecute(() -> helper.assertTrue(mob.position().distanceTo(seen[0]) < 0.5, type + " keeps moving at the door"))
                    .thenExecute(mob::discard)
                    .thenSucceed();
        });
    }

    static void register() {
        // the passage is chick-sized (portinhola): chicks walk through, adult chickens do not fit
        ModGameTests.test("chicken_walks_through_open_coop_door", helper -> {
            pen(helper, true);
            Chicken chicken = walker(helper, EntityTypes.CHICKEN);
            chicken.setBaby(true);
            helper.startSequence()
                    .thenWaitUntil(() -> helper.assertTrue(inPen(helper, chicken), "chicken reaches the pen through the door"))
                    .thenExecute(chicken::discard)
                    .thenSucceed();
        });
        stayOut("fox_blocked_by_open_coop_door", EntityTypes.FOX, true);
        stayOut("closed_coop_door_blocks_chicken", EntityTypes.CHICKEN, false);
        stayOut("adult_chicken_does_not_fit_open_coop_door", EntityTypes.CHICKEN, true);

        // a chicken standing in the passage when the door closes must not end up on top of it (and walk off over the wire)
        ModGameTests.test("coop_door_closing_on_chicken", helper -> {
            pen(helper, true);
            helper.setBlock(DOOR.above(), Blocks.AIR);
            Chicken chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, DOOR);
            chicken.setBaby(true);
            BlockPos door = helper.absolutePos(DOOR);
            BlockPos target = helper.absolutePos(START);
            helper.onEachTick(() -> {
                if (chicken.getNavigation().isDone()) {
                    chicken.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
                }
            });
            helper.startSequence()
                    .thenExecute(() -> helper.useBlock(DOOR))
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, false))
                    .thenExecuteFor(200, () -> helper.assertTrue(chicken.getY() < door.getY() + 0.9, "chicken climbed onto the closed door"))
                    .thenExecute(() -> helper.assertFalse(chicken.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(door)), "chicken still inside the closed door"))
                    .thenExecute(chicken::discard)
                    .thenSucceed();
        });

        // spec §6: fences, walls and chicken wire join the door's sides; the notebook counts it
        ModGameTests.test("coop_door_joins_fence_wall_and_wire", helper -> {
            helper.setBlock(DOOR.east(), Blocks.OAK_FENCE);
            helper.setBlock(DOOR.west(), Blocks.COBBLESTONE_WALL);
            helper.setBlock(DOOR.north(), ModBlocks.CHICKEN_WIRE.get());
            helper.setBlock(DOOR, ModBlocks.COOP_DOOR.get());
            helper.assertBlockProperty(DOOR.east(), FenceBlock.WEST, true);
            helper.assertBlockProperty(DOOR.west(), WallBlock.EAST, WallSide.LOW);
            helper.assertBlockProperty(DOOR.north(), CrossCollisionBlock.SOUTH, true);
            // as tall as the wire beside it, or a chicken jumps onto the door and over the fence
            double top = helper.getBlockState(DOOR).getCollisionShape(helper.getLevel(), helper.absolutePos(DOOR), CollisionContext.empty()).max(Direction.Axis.Y);
            helper.assertValueEqual(top, 1.5, "blocking collision height");
            CoopSnapshot snapshot = CoopSurvey.collect(helper.getLevel(), helper.absolutePos(DOOR));
            helper.assertValueEqual(snapshot.doors(), 1, "doors in the notebook");
            helper.assertValueEqual(snapshot.doorsOpen(), 1, "open doors in the notebook");
            helper.succeed();
        });

        // spec §4: redstone opens the door at night; losing the signal hands it back to the clock
        ModGameTests.test("redstone_opens_coop_door_at_night", helper -> {
            helper.setBlock(DOOR, ModBlocks.COOP_DOOR.get());
            helper.startSequence()
                    .thenWaitUntil(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, false))
                    .thenExecute(() -> helper.setBlock(DOOR.east(), Blocks.REDSTONE_BLOCK))
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, true))
                    .thenExecute(() -> helper.setBlock(DOOR.east(), Blocks.AIR))
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, false))
                    .thenSucceed();
        });

        // spec §4/§8: /time set 13000 closes, /time set 0 opens; a manual close ends at the next transition
        ModGameTests.test("time_set_closes_and_opens_coop_door", helper -> {
            helper.setBlock(DOOR, ModBlocks.COOP_DOOR.get());
            helper.startSequence()
                    .thenIdle(5)
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, true))
                    .thenExecute(() -> helper.useBlock(DOOR))
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, false))
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.MANUAL, true))
                    .thenIdle(CoopDoorRules.RECHECK_TICKS + 10)
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, false))
                    .thenExecute(() -> helper.setTime(13000))
                    .thenWaitUntil(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.MANUAL, false))
                    .thenExecute(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, false))
                    .thenExecute(() -> helper.setTime(0))
                    .thenWaitUntil(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, true))
                    .thenExecute(() -> helper.setTime(13000))
                    .thenWaitUntil(() -> helper.assertBlockProperty(DOOR, CoopDoorBlock.OPEN, false))
                    .thenSucceed();
        });
    }
}
