package dev.peckandperch.gametest;

import dev.peckandperch.ModAdvancements;
import dev.peckandperch.nest.BroodingMachine;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;

/** Spec §3: each Husbandry advancement reaches a player standing nearby. */
final class AdvancementGameTests {

    private AdvancementGameTests() {
    }

    static void register() {
        ModGameTests.test("laying_awards_home_sweet_home", helper -> {
            helper.setBlock(new BlockPos(5, 1, 5), ModBlocks.NEST.get());
            ServerPlayer player = watcher(helper);
            LayingGameTests.layNow(helper.spawn(EntityTypes.CHICKEN, new BlockPos(0, 1, 5)));
            helper.startSequence()
                    .thenWaitUntil(() -> helper.assertValueEqual(LayingGameTests.nest(helper).eggCount(), 1, "eggs in nest"))
                    .thenExecute(() -> assertAwarded(helper, player, ModAdvancements.HOME_SWEET_HOME))
                    .thenSucceed();
        });

        ModGameTests.test("hatching_awards_which_came_first", helper -> {
            ServerPlayer player = watcher(helper);
            // a few ticks after the player joins, as in the other two tests
            helper.runAtTickTime(5, () -> {
                NestBlockEntity nest = BroodingGameTests.nest(helper, BroodingMachine.MIN_FERTILE, 0);
                BroodingGameTests.sittingHen(helper, nest);
                BroodingGameTests.tick(helper, nest, BroodingMachine.HATCH_TICKS);
                helper.assertValueEqual(helper.getEntities(EntityTypes.CHICKEN).stream().filter(c -> c.isBaby()).count(), (long) BroodingMachine.MIN_FERTILE, "chicks");
                assertAwarded(helper, player, ModAdvancements.WHICH_CAME_FIRST);
                helper.succeed();
            });
        });

        ModGameTests.test("crow_awards_cocorico", helper -> {
            helper.setTime(23950);
            ServerPlayer player = watcher(helper);
            RoosterGameTests.chicken(helper, true);
            helper.runAtTickTime(450, () -> {
                assertAwarded(helper, player, ModAdvancements.COCK_A_DOODLE_DOO);
                helper.succeed();
            });
        });
    }

    /** A player at the middle of the test area; removed again by {@link #assertAwarded} so later tests see no player. */
    @SuppressWarnings("removal")
    private static ServerPlayer watcher(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(5, 1, 7));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        return player;
    }

    private static void assertAwarded(GameTestHelper helper, ServerPlayer player, Identifier advancement) {
        boolean done = ModAdvancements.isDone(player, advancement);
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(done, advancement + " not awarded");
    }
}
