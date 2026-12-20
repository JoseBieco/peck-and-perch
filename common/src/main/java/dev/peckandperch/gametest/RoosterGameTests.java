package dev.peckandperch.gametest;

import dev.peckandperch.chicken.RoosterAvoidGoal;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.chicken.RoosterRules;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;

final class RoosterGameTests {

    private RoosterGameTests() {
    }

    static void register() {
        // spec §6: the day clock passes 0–200 between ticks 50 and 250. The clock is set here, not only by the
        // peckandperch:dawn environment (which keeps these tests out of the default batch): the batch may start late.
        ModGameTests.test("rooster_crows_once_at_dawn", helper -> {
            helper.setTime(23950);
            RoosterChicken rooster = chicken(helper, true);
            helper.runAtTickTime(450, () -> {
                helper.assertValueEqual(rooster.peckandperch$crowCount(), 1, "crows after one dawn (clock " + helper.getLevel().getDefaultClockTime() + ")");
                helper.succeed();
            });
        });
        ModGameTests.test("hen_never_crows", helper -> {
            helper.setTime(23950);
            RoosterChicken hen = chicken(helper, false);
            helper.runAtTickTime(450, () -> {
                helper.assertValueEqual(hen.peckandperch$crowCount(), 0, "hen crows");
                helper.succeed();
            });
        });

        // spec §6: predators within 8 blocks of an adult rooster back off
        ModGameTests.test("ocelot_flees_rooster", helper -> {
            // corner to corner, so the test area has room to get more than 8 blocks away
            RoosterChicken rooster = chicken(helper, true, new BlockPos(1, 1, 1));
            Ocelot ocelot = helper.spawn(EntityTypes.OCELOT, new BlockPos(4, 1, 4), EntitySpawnReason.NATURAL);
            helper.succeedWhen(() -> helper.assertTrue(ocelot.distanceTo((Chicken) rooster) > RoosterRules.PREDATOR_AVOID_RADIUS - 0.5,
                    "ocelot distance " + ocelot.distanceTo((Chicken) rooster)));
        });
        ModGameTests.test("fox_gets_rooster_avoidance", helper -> {
            Fox fox = helper.spawn(EntityTypes.FOX, new BlockPos(5, 1, 5), EntitySpawnReason.NATURAL);
            helper.assertTrue(fox.getGoalSelector().getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof RoosterAvoidGoal),
                    "fox has no rooster avoid goal");
            helper.succeed();
        });

        // spec §6: two adult roosters closer than 6 blocks shove apart without damage; checked at tick 20,
        // before random strolling could separate them, then the younger keeps walking off
        ModGameTests.test("roosters_push_apart", helper -> {
            Chicken a = (Chicken) chicken(helper, true, new BlockPos(4, 1, 5));
            Chicken b = (Chicken) chicken(helper, true, new BlockPos(6, 1, 5));
            a.setNoAi(false);
            b.setNoAi(false);
            helper.runAtTickTime(20, () -> helper.assertTrue(a.distanceTo(b) >= 4, "roosters only " + a.distanceTo(b) + " apart at tick 20"));
            helper.succeedWhen(() -> {
                helper.assertTrue(helper.getTick() > 20, "waiting for the tick 20 check");
                helper.assertTrue(a.distanceTo(b) >= RoosterRules.RIVAL_RADIUS, "roosters still " + a.distanceTo(b) + " apart");
                helper.assertTrue(a.getHealth() == a.getMaxHealth() && b.getHealth() == b.getMaxHealth(), "a rooster took damage");
            });
        });
    }

    private static RoosterChicken chicken(GameTestHelper helper, boolean rooster) {
        return chicken(helper, rooster, new BlockPos(5, 1, 5));
    }

    private static RoosterChicken chicken(GameTestHelper helper, boolean rooster, BlockPos pos) {
        Chicken chicken = helper.spawn(EntityTypes.CHICKEN, pos);
        chicken.setNoAi(true);
        ((RoosterChicken) chicken).peckandperch$setRooster(rooster);
        return (RoosterChicken) chicken;
    }
}
