package dev.peckandperch.gametest;

import dev.peckandperch.coop.ChickenWireBlock;
import dev.peckandperch.coop.CoopSnapshot;
import dev.peckandperch.coop.CoopSurvey;
import dev.peckandperch.coop.FeederBlockEntity;
import dev.peckandperch.coop.IncubatorBlock;
import dev.peckandperch.coop.IncubatorBlockEntity;
import dev.peckandperch.coop.IncubatorRules;
import dev.peckandperch.perch.PerchSeats;
import dev.peckandperch.registry.ModBlocks;
import dev.peckandperch.registry.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.List;
import java.util.function.Supplier;

/** Extras §4: incubator, feeder, chicken wire and the coop board's survey. */
final class CoopGameTests {

    private static final BlockPos HEAT = new BlockPos(2, 1, 2);
    private static final BlockPos INCUBATOR = HEAT.above();

    private CoopGameTests() {
    }

    static ItemStack fertileEgg() {
        ItemStack egg = new ItemStack(Items.BROWN_EGG);
        egg.set(ModComponents.FERTILE.get(), Unit.INSTANCE);
        return egg;
    }

    private static IncubatorBlockEntity incubator(GameTestHelper helper) {
        helper.setBlock(INCUBATOR, ModBlocks.INCUBATOR.get());
        IncubatorBlockEntity incubator = helper.getBlockEntity(INCUBATOR, IncubatorBlockEntity.class);
        helper.assertTrue(incubator.addEgg(fertileEgg()), "a fertile egg goes in");
        helper.assertFalse(incubator.addEgg(new ItemStack(Items.EGG)), "an infertile egg is refused");
        return incubator;
    }

    static void register() {
        // the E2 blocks drop themselves when broken (their contents were already dropped by the container rule)
        ModGameTests.test("coop_blocks_drop_themselves", helper -> {
            List<Supplier<Block>> blocks = List.of(ModBlocks.FEEDER, ModBlocks.INCUBATOR, ModBlocks.CHICKEN_WIRE, ModBlocks.COOP_BOARD);
            for (int i = 0; i < blocks.size(); i++) {
                BlockPos pos = new BlockPos(2 + 2 * i, 1, 5);
                helper.setBlock(pos, blocks.get(i).get());
                helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
                helper.assertItemEntityPresent(blocks.get(i).get().asItem(), pos, 1.0);
            }
            helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12)).forEach(ItemEntity::discard);
            helper.succeed();
        });

        ModGameTests.test("incubator_on_campfire_hatches", helper -> {
            helper.setBlock(HEAT, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
            IncubatorBlockEntity incubator = incubator(helper);
            incubator.setProgress(0, IncubatorRules.HATCH_TICKS - 40);
            AABB around = new AABB(helper.absolutePos(INCUBATOR)).inflate(2);
            helper.succeedWhen(() -> {
                helper.assertBlockProperty(INCUBATOR, IncubatorBlock.LIT, true);
                List<Chicken> chicks = helper.getLevel().getEntitiesOfClass(Chicken.class, around, Chicken::isBaby);
                helper.assertValueEqual(chicks.size(), 1, "chicks hatched");
                helper.assertValueEqual(incubator.eggCount(), 0, "eggs left");
                chicks.forEach(Chicken::discard);
            });
        });

        ModGameTests.test("incubator_on_stone_waits", helper -> {
            helper.setBlock(HEAT, Blocks.STONE);
            IncubatorBlockEntity incubator = incubator(helper);
            helper.runAfterDelay(60, () -> {
                helper.assertValueEqual(incubator.progress(0), 0, "progress without heat");
                helper.assertBlockProperty(INCUBATOR, IncubatorBlock.LIT, false);
                helper.assertBlockProperty(INCUBATOR, IncubatorBlock.EGG[0], 1);
                helper.succeed();
            });
        });

        ModGameTests.test("feeder_grows_chick_faster", helper -> {
            BlockPos feederPos = new BlockPos(1, 1, 1);
            helper.setBlock(feederPos, ModBlocks.FEEDER.get());
            FeederBlockEntity feeder = helper.getBlockEntity(feederPos, FeederBlockEntity.class);
            ItemStack seeds = new ItemStack(Items.WHEAT_SEEDS, 10);
            feeder.fill(seeds, false);
            helper.assertValueEqual(seeds.getCount(), 0, "seeds left in hand");
            Chicken fed = chick(helper, new BlockPos(2, 1, 2));
            Chicken unfed = chick(helper, new BlockPos(10, 1, 10));
            feeder.feedChicks(helper.getLevel());
            helper.assertTrue(fed.getAge() > unfed.getAge(), "the chick by the feeder grew more: " + fed.getAge() + " vs " + unfed.getAge());
            helper.assertValueEqual(feeder.seeds(), 9, "seeds after one meal");
            fed.discard();
            unfed.discard();
            helper.succeed();
        });

        ModGameTests.test("chicken_wire_connects_to_fence", helper -> {
            BlockPos wire = new BlockPos(4, 1, 5);
            BlockPos fence = wire.east();
            helper.setBlock(wire, ModBlocks.CHICKEN_WIRE.get());
            helper.setBlock(fence, Blocks.OAK_FENCE);
            helper.setBlock(fence.east(), ModBlocks.CHICKEN_WIRE.get());
            helper.assertBlockProperty(wire, CrossCollisionBlock.EAST, true);
            helper.assertBlockProperty(fence, FenceBlock.EAST, true);
            double top = helper.getBlockState(wire).getCollisionShape(helper.getLevel(), helper.absolutePos(wire), CollisionContext.empty()).max(net.minecraft.core.Direction.Axis.Y);
            helper.assertValueEqual(top, 1.5, "collision height");
            helper.assertTrue(helper.getBlockState(wire).getBlock() instanceof ChickenWireBlock, "wire placed");
            helper.succeed();
        });

        // own environment (peckandperch:coop_survey): the 24-block survey would count other tests' chickens
        ModGameTests.test("coop_survey_counts", helper -> {
            BlockPos board = new BlockPos(5, 1, 5);
            helper.setBlock(board, ModBlocks.COOP_BOARD.get());
            helper.setBlock(new BlockPos(2, 1, 2), ModBlocks.NEST.get());
            helper.setBlock(new BlockPos(8, 1, 2), ModBlocks.PERCH.get());
            helper.setBlock(new BlockPos(2, 1, 8), ModBlocks.FEEDER.get());
            helper.getBlockEntity(new BlockPos(2, 1, 8), FeederBlockEntity.class).fill(new ItemStack(Items.WHEAT_SEEDS, 5), false);
            Chicken hen = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, new BlockPos(7, 1, 7));
            Chicken chick = chick(helper, new BlockPos(8, 1, 8));
            CoopSnapshot snapshot = CoopSurvey.collect(helper.getLevel(), helper.absolutePos(board));
            helper.assertValueEqual(snapshot.nests(), 1, "nests");
            helper.assertValueEqual(snapshot.perchSeats(), PerchSeats.COUNT, "perch seats");
            helper.assertValueEqual(snapshot.feeders(), List.of(5), "feeders");
            helper.assertValueEqual(snapshot.chicks(), 1, "chicks");
            helper.assertValueEqual(snapshot.hens() + snapshot.roosters(), 1, "adults");
            hen.discard();
            chick.discard();
            // the test area outlives the test: its perch and nest would draw the next test's chickens away
            for (BlockPos pos : List.of(board, new BlockPos(2, 1, 2), new BlockPos(8, 1, 2), new BlockPos(2, 1, 8))) {
                helper.setBlock(pos, Blocks.AIR);
            }
            helper.succeed();
        });
    }

    private static Chicken chick(GameTestHelper helper, BlockPos pos) {
        Chicken chick = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, pos);
        chick.setAge(AgeableMob.BABY_START_AGE);
        return chick;
    }
}
