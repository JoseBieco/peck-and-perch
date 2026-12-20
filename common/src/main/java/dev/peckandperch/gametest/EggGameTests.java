package dev.peckandperch.gametest;

import dev.peckandperch.nest.EggRot;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import dev.peckandperch.registry.ModComponents;
import dev.peckandperch.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Extras §3.3: rotting in the nest and the thrown rotten egg. */
final class EggGameTests {

    private static final BlockPos NEST = new BlockPos(5, 1, 5);

    private EggGameTests() {
    }

    static void register() {
        ModGameTests.test("nest_infertile_egg_rots", helper -> {
            helper.setBlock(NEST, ModBlocks.NEST.get());
            NestBlockEntity nest = (NestBlockEntity) helper.getBlockEntity(NEST, NestBlockEntity.class);
            ItemStack fertile = new ItemStack(Items.EGG);
            fertile.set(ModComponents.FERTILE.get(), net.minecraft.util.Unit.INSTANCE);
            nest.addEgg(new ItemStack(Items.EGG));
            nest.addEgg(fertile);
            long now = helper.getLevel().getGameTime();
            nest.rot(now + EggRot.ROT_TICKS - 1);
            helper.assertTrue(nest.getItem(0).is(Items.EGG), "egg still fresh a tick early");
            nest.rot(now + EggRot.ROT_TICKS);
            helper.assertTrue(nest.getItem(0).is(ModItems.ROTTEN_EGG.get()), "infertile egg rots after three days");
            helper.assertTrue(nest.getItem(1).is(Items.EGG), "fertile egg never rots");
            helper.succeed();
        });

        ModGameTests.test("rotten_egg_makes_nausea_cloud", helper -> {
            Vec3 above = helper.absoluteVec(new Vec3(5.5, 3.5, 5.5));
            ThrownEgg egg = new ThrownEgg(helper.getLevel(), above.x, above.y, above.z, new ItemStack(ModItems.ROTTEN_EGG.get()));
            egg.setDeltaMovement(0, -0.5, 0);
            helper.getLevel().addFreshEntity(egg);
            helper.succeedWhen(() -> {
                helper.assertEntityPresent(net.minecraft.world.entity.EntityTypes.AREA_EFFECT_CLOUD);
                helper.assertEntityNotPresent(net.minecraft.world.entity.EntityTypes.CHICKEN);
                helper.assertTrue(helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, helper.getBounds()).getFirst().getRadius() > 2,
                        "cloud has the 2.5 radius");
            });
        });
    }
}
