package dev.peckandperch.gametest;

import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

final class InteractionGameTests {

    private static final BlockPos NEST = new BlockPos(5, 1, 5);

    private InteractionGameTests() {
    }

    static void register() {
        ModGameTests.test("empty_hand_takes_egg", helper -> {
            NestBlockEntity nest = nestWithEggs(helper, 2);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            helper.useBlock(NEST, player);
            helper.assertValueEqual(nest.eggCount(), 1, "eggs in nest");
            helper.assertTrue(player.getInventory().contains(stack -> stack.is(Items.EGG)), "player should get the egg");
            helper.succeed();
        });

        ModGameTests.test("egg_in_hand_adds_egg", helper -> {
            NestBlockEntity nest = nestWithEggs(helper, 3);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BROWN_EGG, 2));
            helper.useBlock(NEST, player);
            helper.assertValueEqual(nest.eggCount(), 4, "eggs in nest");
            helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "eggs left in hand");
            helper.useBlock(NEST, player); // nest is full now
            helper.assertValueEqual(nest.eggCount(), 4, "eggs in full nest");
            helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "eggs left in hand after full nest");
            helper.succeed();
        });

        ModGameTests.test("other_item_does_nothing", helper -> {
            NestBlockEntity nest = nestWithEggs(helper, 2);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT, 5));
            helper.useBlock(NEST, player);
            helper.assertValueEqual(nest.eggCount(), 2, "eggs in nest");
            helper.assertValueEqual(player.getMainHandItem().getCount(), 5, "wheat in hand");
            helper.assertFalse(player.getInventory().contains(stack -> stack.is(Items.EGG)), "player should not get an egg");
            helper.succeed();
        });
    }

    private static NestBlockEntity nestWithEggs(GameTestHelper helper, int eggs) {
        helper.setBlock(NEST, ModBlocks.NEST.get());
        NestBlockEntity nest = helper.getBlockEntity(NEST, NestBlockEntity.class);
        for (int i = 0; i < eggs; i++) {
            nest.addEgg(new ItemStack(Items.EGG));
        }
        return nest;
    }
}
