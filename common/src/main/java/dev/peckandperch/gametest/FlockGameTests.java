package dev.peckandperch.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;

final class FlockGameTests {

    private FlockGameTests() {
    }

    static void register() {
        // spec §6: a chicken with nobody within 3 blocks walks to the nearest chicken within 16
        ModGameTests.test("lonely_chicken_rejoins_flock", helper -> {
            Chicken anchor = helper.spawn(EntityTypes.CHICKEN, new BlockPos(1, 1, 1));
            anchor.setNoAi(true);
            Chicken lonely = helper.spawn(EntityTypes.CHICKEN, new BlockPos(9, 1, 9));
            helper.succeedWhen(() -> helper.assertTrue(lonely.distanceTo(anchor) <= 3.5, "lonely chicken distance " + lonely.distanceTo(anchor)));
        });
    }
}
