package dev.peckandperch.gametest;

import dev.peckandperch.chicken.AlarmChicken;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.mixin.MobAccessor;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Extras §3.1–3.2. Each test runs in an environment of its own: a fox reacts to anything within
 * 16 blocks, which reaches into neighbouring test areas.
 */
final class PredatorGameTests {

    private static final BlockPos BROODING_NEST = new BlockPos(3, 1, 5);
    private static final BlockPos OPEN_NEST = new BlockPos(9, 1, 5);

    private PredatorGameTests() {
    }

    static void register() {
        // the brooding nest is the closer one: a fox ignoring the rule would raid it first
        ModGameTests.test("fox_steals_only_from_unattended_nest", helper -> {
            NestBlockEntity brooding = nestWithEggs(helper, BROODING_NEST, 2);
            NestBlockEntity open = nestWithEggs(helper, OPEN_NEST, 2);
            Chicken hen = helper.spawn(EntityTypes.CHICKEN, Vec3.atBottomCenterOf(BROODING_NEST).add(0, 0.5, 0));
            hen.setNoAi(true);
            ((RoosterChicken) hen).peckandperch$setRooster(false);
            ((RoosterChicken) hen).peckandperch$setBroody(true);
            helper.assertTrue(brooding.tryClaim(hen), "hen should claim the nest");
            Fox fox = helper.spawn(EntityTypes.FOX, new BlockPos(1, 1, 5));
            ((MobAccessor) fox).peckandperch$targetSelector().removeAllGoals(goal -> true); // no hunting the hen
            helper.succeedWhen(() -> {
                helper.assertTrue(fox.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.EGG), "fox carries an egg");
                helper.assertValueEqual(open.eggCount(), 1, "eggs left in the open nest");
                helper.assertValueEqual(brooding.eggCount(), 2, "eggs left under the brooding hen");
                List.of(fox, hen).forEach(e -> e.discard());
                helper.setBlock(BROODING_NEST, Blocks.AIR);
                helper.setBlock(OPEN_NEST, Blocks.AIR);
            });
        });

        // chicken A sees the fox; B is out of the fox's sight range but hears A
        ModGameTests.test("alarm_makes_flock_panic", helper -> {
            Fox fox = helper.spawnWithNoFreeWill(EntityTypes.FOX, new BlockPos(1, 1, 4));
            Chicken a = hen(helper, 1, 1);
            Chicken b = hen(helper, 10, 10);
            helper.succeedWhen(() -> {
                helper.assertTrue(((AlarmChicken) a).peckandperch$isAlarmed(), "the chicken that saw the fox is alarmed");
                helper.assertTrue(b.getGoalSelector().getAvailableGoals().stream().anyMatch(g -> g.isRunning() && g.getGoal() instanceof PanicGoal),
                        "the chicken out of sight panics too");
                List.of(fox, a, b).forEach(e -> e.discard());
            });
        });
    }

    private static NestBlockEntity nestWithEggs(GameTestHelper helper, BlockPos pos, int eggs) {
        helper.setBlock(pos, ModBlocks.NEST.get());
        NestBlockEntity nest = helper.getBlockEntity(pos, NestBlockEntity.class);
        for (int i = 0; i < eggs; i++) {
            nest.addEgg(new ItemStack(Items.EGG));
        }
        return nest;
    }

    private static Chicken hen(GameTestHelper helper, int x, int z) {
        Chicken chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(x, 1, z));
        ((RoosterChicken) chicken).peckandperch$setRooster(false);
        return chicken;
    }
}
