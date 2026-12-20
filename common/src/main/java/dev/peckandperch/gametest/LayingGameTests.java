package dev.peckandperch.gametest;

import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.nest.NestingChicken;
import dev.peckandperch.registry.ModBlocks;
import dev.peckandperch.registry.ModPoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class LayingGameTests {

    private static final BlockPos NEST = new BlockPos(5, 1, 5);

    private LayingGameTests() {
    }

    static void register() {
        // spec §10: a chicken 5 blocks from a nest lays into it
        ModGameTests.test("chicken_lays_in_nearby_nest", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            layNow(helper.spawn(EntityTypes.CHICKEN, new BlockPos(0, 1, 5)));
            helper.succeedWhen(() -> {
                helper.assertValueEqual(nest(helper).eggCount(), 1, "eggs in nest");
                helper.assertValueEqual(groundEggs(helper), 0, "eggs on the ground");
            });
        });

        ModGameTests.test("removed_chicken_drops_pending_egg", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            Chicken chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(0, 1, 0));
            layNow(chicken);
            helper.runAtTickTime(3, () -> {
                helper.assertFalse(((NestingChicken) chicken).peckandperch$getPendingEgg().isEmpty(), "chicken should be carrying an egg");
                chicken.discard();
            });
            helper.succeedWhen(() -> {
                helper.assertValueEqual(groundEggs(helper), 1, "eggs on the ground");
                helper.assertValueEqual(nest(helper).eggCount(), 0, "eggs in nest");
                helper.assertTrue(nestTicketFree(helper), "nest ticket should be released");
            });
        });

        ModGameTests.test("nest_broken_midway", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            Chicken chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(0, 1, 0));
            layNow(chicken);
            helper.runAtTickTime(3, () -> helper.destroyBlock(NEST));
            helper.succeedWhen(() -> {
                helper.assertValueEqual(groundEggs(helper), 1, "eggs on the ground");
                helper.assertTrue(((NestingChicken) chicken).peckandperch$getPendingEgg().isEmpty(), "chicken should give up");
            });
        });

        registerNestChoiceTests();

        ModGameTests.test("full_nest_falls_back_to_ground", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            for (int i = 0; i < NestBlockEntity.SLOTS; i++) {
                nest(helper).addEgg(new ItemStack(Items.EGG));
            }
            layNow(helper.spawn(EntityTypes.CHICKEN, new BlockPos(0, 1, 5)));
            helper.succeedWhen(() -> {
                helper.assertValueEqual(groundEggs(helper), 1, "eggs on the ground");
                helper.assertValueEqual(nest(helper).eggCount(), NestBlockEntity.SLOTS, "eggs in nest");
            });
        });
    }

    static void registerNestChoiceTests() {
        // reported in play: a full nest and a nest with 1 egg; the hen in front of the full one must use the other
        ModGameTests.test("full_nest_hen_uses_other_nest", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            for (int i = 0; i < NestBlockEntity.SLOTS; i++) {
                nest(helper).addEgg(new ItemStack(Items.EGG));
            }
            BlockPos other = new BlockPos(8, 1, 8);
            helper.setBlock(other, ModBlocks.NEST.get());
            helper.getBlockEntity(other, NestBlockEntity.class).addEgg(new ItemStack(Items.EGG));
            layNow(helper.spawn(EntityTypes.CHICKEN, new BlockPos(5, 1, 3)));
            helper.succeedWhen(() -> {
                helper.assertValueEqual(helper.getBlockEntity(other, NestBlockEntity.class).eggCount(), 2, "eggs in the other nest");
                helper.assertValueEqual(groundEggs(helper), 0, "eggs on the ground");
            });
        });

        // a broody hen sits on her nest and cannot walk to another one, so she stops laying (as real broody hens do)
        ModGameTests.test("broody_hen_does_not_lay", helper -> {
            Chicken hen = helper.spawn(EntityTypes.CHICKEN, new BlockPos(5, 1, 5));
            hen.setNoAi(true);
            layNow(hen);
            ((RoosterChicken) hen).peckandperch$setBroody(true);
            helper.runAtTickTime(60, () -> {
                helper.assertValueEqual(groundEggs(helper), 0, "eggs on the ground");
                helper.assertTrue(((NestingChicken) hen).peckandperch$getPendingEgg().isEmpty(), "broody hen carries an egg");
                helper.succeed();
            });
        });
    }

    static void layNow(Chicken chicken) {
        ((RoosterChicken) chicken).peckandperch$setRooster(false);
        chicken.eggTime = 1;
    }

    static NestBlockEntity nest(GameTestHelper helper) {
        return helper.getBlockEntity(NEST, NestBlockEntity.class);
    }

    static int groundEggs(GameTestHelper helper) {
        return helper.getEntities(EntityTypes.ITEM).stream()
                .map(ItemEntity::getItem)
                .filter(NestBlockEntity::isNestEgg)
                .mapToInt(ItemStack::getCount)
                .sum();
    }

    private static boolean nestTicketFree(GameTestHelper helper) {
        var poi = helper.getLevel().getPoiManager();
        BlockPos pos = helper.absolutePos(NEST);
        boolean free = poi.take(h -> h.is(ModPoiTypes.NEST), (h, p) -> p.equals(pos), pos, 1).isPresent();
        if (free) {
            poi.release(pos);
        }
        return free;
    }
}
