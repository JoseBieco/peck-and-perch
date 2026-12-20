package dev.peckandperch.gametest;

import dev.peckandperch.Constants;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/**
 * Spec §11.7: 100 chickens in one chunk without a noticeable TPS drop. Runs alone in the
 * peckandperch:night environment, so the server's 100-tick average is this test's cost.
 */
final class PerformanceGameTests {

    private static final int CHICKENS = 100;
    /** Half of the 50 ms a tick may take at 20 TPS. */
    private static final double BUDGET_MS = 25;

    private PerformanceGameTests() {
    }

    static void register() {
        ModGameTests.test("hundred_chickens_tick_budget", helper -> {
            helper.setTime(18000);
            helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.NEST.get());
            helper.setBlock(new BlockPos(9, 1, 1), ModBlocks.NEST.get());
            helper.setBlock(new BlockPos(5, 1, 9), ModBlocks.PERCH.get());
            for (int x = 1; x <= 9; x++) {
                helper.setBlock(new BlockPos(x, 1, 10), Blocks.OAK_FENCE);
            }
            List<Chicken> chickens = new ArrayList<>();
            for (int i = 0; i < CHICKENS; i++) {
                chickens.add(helper.spawn(EntityTypes.CHICKEN, new BlockPos(1 + i % 9, 1, 2 + (i / 9) % 7)));
            }
            // ticks 200-300: night, everyone looks for a perch; 500-600: day, foraging and laying
            helper.runAtTickTime(300, () -> {
                check(helper, "night");
                helper.setTime(6000);
            });
            helper.runAtTickTime(600, () -> {
                // the test area outlives the test: its chickens, perch, fence and nests would draw later tests' chickens away
                chickens.forEach(Chicken::discard);
                for (int x = 1; x <= 9; x++) {
                    helper.setBlock(new BlockPos(x, 1, 10), Blocks.AIR);
                }
                for (BlockPos pos : List.of(new BlockPos(1, 1, 1), new BlockPos(9, 1, 1), new BlockPos(5, 1, 9))) {
                    helper.setBlock(pos, Blocks.AIR);
                }
                check(helper, "day");
                helper.succeed();
            });
        });
    }

    private static void check(GameTestHelper helper, String phase) {
        double ms = helper.getLevel().getServer().getAverageTickTimeNanos() / 1.0e6;
        Constants.LOG.info("Peck & Perch performance: {} chickens, {}: {} ms per server tick", CHICKENS, phase, String.format("%.2f", ms));
        helper.assertTrue(ms < BUDGET_MS, phase + " tick took " + ms + " ms with " + CHICKENS + " chickens");
    }
}
