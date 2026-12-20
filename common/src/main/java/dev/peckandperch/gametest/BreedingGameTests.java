package dev.peckandperch.gametest;

import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;

/** With rooster_required on, breeding needs a rooster and a hen, and the hen lays a fertile egg instead of a chick appearing. */
final class BreedingGameTests {

    private static final BlockPos NEST = new BlockPos(5, 1, 8);

    private BreedingGameTests() {
    }

    static void register() {
        ModGameTests.test("two_hens_cannot_mate", helper -> {
            Chicken hen = chicken(helper, false, new BlockPos(4, 1, 4));
            Chicken other = chicken(helper, false, new BlockPos(6, 1, 4));
            Chicken rooster = chicken(helper, true, new BlockPos(5, 1, 3));
            helper.assertFalse(hen.canMate(other), "two hens mated");
            helper.assertTrue(hen.canMate(rooster), "hen and rooster cannot mate");
            helper.succeed();
        });

        ModGameTests.test("bred_hen_lays_fertile_egg", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            Chicken hen = chicken(helper, false, new BlockPos(4, 1, 4));
            Chicken rooster = chicken(helper, true, new BlockPos(6, 1, 4));
            rooster.spawnChildFromBreeding(helper.getLevel(), hen);
            helper.succeedWhen(() -> {
                helper.assertValueEqual(helper.getEntities(EntityTypes.CHICKEN).stream().filter(Chicken::isBaby).count(), 0L, "chicks");
                NestBlockEntity nest = helper.getBlockEntity(NEST, NestBlockEntity.class);
                helper.assertValueEqual(nest.fertileCount(), 1, "fertile eggs in the nest");
            });
        });

        // environment peckandperch:no_rooster_required turns the gamerule off: vanilla breeding
        ModGameTests.test("breeding_is_vanilla_without_rooster_rule", helper -> {
            Chicken hen = chicken(helper, false, new BlockPos(4, 1, 4));
            Chicken other = chicken(helper, false, new BlockPos(6, 1, 4));
            helper.assertTrue(hen.canMate(other), "two hens should mate when no rooster is required");
            hen.spawnChildFromBreeding(helper.getLevel(), other);
            helper.assertValueEqual(helper.getEntities(EntityTypes.CHICKEN).stream().filter(Chicken::isBaby).count(), 1L, "chicks");
            helper.succeed();
        });
    }

    private static Chicken chicken(GameTestHelper helper, boolean rooster, BlockPos pos) {
        Chicken chicken = helper.spawn(EntityTypes.CHICKEN, pos);
        ((RoosterChicken) chicken).peckandperch$setRooster(rooster);
        chicken.setInLove(null);
        return chicken;
    }
}
