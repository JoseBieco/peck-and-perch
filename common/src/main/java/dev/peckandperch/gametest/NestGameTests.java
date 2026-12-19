package dev.peckandperch.gametest;

import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

final class NestGameTests {

    private static final BlockPos NEST = new BlockPos(5, 2, 5);

    private NestGameTests() {
    }

    static void register() {
        ModGameTests.test("hopper_pulls_egg_from_nest", helper -> {
            helper.setBlock(NEST.below(), Blocks.HOPPER);
            helper.setBlock(NEST, ModBlocks.NEST.get());
            helper.getBlockEntity(NEST, NestBlockEntity.class).addEgg(new ItemStack(Items.EGG));
            helper.succeedWhen(() -> {
                helper.assertContainerContains(NEST.below(), Items.EGG);
                helper.assertTrue(helper.getBlockEntity(NEST, NestBlockEntity.class).isEmpty(), "nest should be empty");
            });
        });
    }
}
