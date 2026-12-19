package dev.peckandperch.gametest;

import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.ItemStack;

final class SexGameTests {

    private static final BlockPos NEST = new BlockPos(5, 1, 5);

    private SexGameTests() {
    }

    static void register() {
        // spec §6: roosters never lay
        ModGameTests.test("rooster_never_lays", helper -> {
            Chicken rooster = helper.spawn(EntityTypes.CHICKEN, new BlockPos(2, 1, 2));
            ((RoosterChicken) rooster).peckandperch$setRooster(true);
            rooster.eggTime = 1;
            helper.runAtTickTime(40, () -> {
                helper.assertValueEqual(LayingGameTests.groundEggs(helper), 0, "eggs on the ground");
                helper.succeed();
            });
        });

        // spec §4: with an adult rooster within 16 blocks, eggs laid in the nest are fertile
        ModGameTests.test("egg_fertile_with_rooster_nearby", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            Chicken rooster = helper.spawn(EntityTypes.CHICKEN, new BlockPos(9, 1, 9));
            ((RoosterChicken) rooster).peckandperch$setRooster(true);
            rooster.setNoAi(true);
            LayingGameTests.layNow(helper.spawn(EntityTypes.CHICKEN, new BlockPos(0, 1, 5)));
            helper.succeedWhen(() -> {
                helper.assertValueEqual(LayingGameTests.nest(helper).eggCount(), 1, "eggs in nest");
                helper.assertTrue(NestBlockEntity.isFertile(onlyEgg(LayingGameTests.nest(helper))), "egg should be fertile");
            });
        });

        // spec §2: rooster_required defaults to true, so no rooster means infertile eggs
        ModGameTests.test("egg_infertile_without_rooster", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            LayingGameTests.layNow(helper.spawn(EntityTypes.CHICKEN, new BlockPos(0, 1, 5)));
            helper.succeedWhen(() -> {
                helper.assertValueEqual(LayingGameTests.nest(helper).eggCount(), 1, "eggs in nest");
                helper.assertFalse(NestBlockEntity.isFertile(onlyEgg(LayingGameTests.nest(helper))), "egg should be infertile");
            });
        });

        // spec §6: a chicken gets its sex on its first tick and keeps it; a chosen sex is never re-rolled
        ModGameTests.test("sex_assigned_once", helper -> {
            Chicken fresh = helper.spawn(EntityTypes.CHICKEN, new BlockPos(2, 1, 2));
            Chicken rooster = helper.spawn(EntityTypes.CHICKEN, new BlockPos(6, 1, 6));
            ((RoosterChicken) rooster).peckandperch$setRooster(true);
            helper.runAtTickTime(20, () -> {
                helper.assertTrue(((RoosterChicken) fresh).peckandperch$isSexAssigned(), "fresh chicken should have a sex");
                helper.assertTrue(((RoosterChicken) rooster).peckandperch$isRooster(), "rooster must stay a rooster");
                helper.succeed();
            });
        });
    }

    private static ItemStack onlyEgg(NestBlockEntity nest) {
        return nest.getItem(0);
    }
}
