package dev.peckandperch.gametest;

import dev.peckandperch.chicken.RoosterChicken;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;

final class RoosterGameTests {

    private RoosterGameTests() {
    }

    static void register() {
        // spec §6: environment peckandperch:dawn starts at 23900, so the day clock passes 0–200 between ticks 100 and 300
        ModGameTests.test("rooster_crows_once_at_dawn", helper -> {
            RoosterChicken rooster = chicken(helper, true);
            helper.runAtTickTime(450, () -> {
                helper.assertValueEqual(rooster.peckandperch$crowCount(), 1, "crows after one dawn");
                helper.succeed();
            });
        });
        ModGameTests.test("hen_never_crows", helper -> {
            RoosterChicken hen = chicken(helper, false);
            helper.runAtTickTime(450, () -> {
                helper.assertValueEqual(hen.peckandperch$crowCount(), 0, "hen crows");
                helper.succeed();
            });
        });
    }

    private static RoosterChicken chicken(GameTestHelper helper, boolean rooster) {
        Chicken chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(5, 1, 5));
        chicken.setNoAi(true);
        ((RoosterChicken) chicken).peckandperch$setRooster(rooster);
        return (RoosterChicken) chicken;
    }
}
