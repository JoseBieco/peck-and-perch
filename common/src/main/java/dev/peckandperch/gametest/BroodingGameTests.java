package dev.peckandperch.gametest;

import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.nest.BroodState;
import dev.peckandperch.nest.BroodingMachine;
import dev.peckandperch.nest.NestBlock;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlocks;
import dev.peckandperch.registry.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class BroodingGameTests {

    private static final BlockPos NEST = new BlockPos(5, 2, 5);

    private BroodingGameTests() {
    }

    static void register() {
        // spec §4: a hen with normal AI finds a nest with 3+ fertile eggs within 8 blocks, claims it and sits
        ModGameTests.test("hen_claims_and_sits_on_nest", helper -> {
            BlockPos ground = new BlockPos(5, 1, 5);
            helper.setBlock(ground, ModBlocks.NEST.get());
            NestBlockEntity nest = helper.getBlockEntity(ground, NestBlockEntity.class);
            for (int i = 0; i < 3; i++) {
                ItemStack egg = new ItemStack(Items.EGG);
                egg.set(ModComponents.FERTILE.get(), Unit.INSTANCE);
                nest.addEgg(egg);
            }
            Chicken hen = helper.spawn(EntityTypes.CHICKEN, new BlockPos(1, 1, 5));
            ((RoosterChicken) hen).peckandperch$setRooster(false);
            helper.succeedWhen(() -> {
                helper.assertTrue(nest.isOwnedBy(hen), "hen should own the nest");
                helper.assertTrue(((RoosterChicken) hen).peckandperch$isBroody(), "hen should be brooding");
                helper.assertValueEqual(nest.broodState(), BroodState.BROODY, "nest state");
            });
        });

        // spec §4: 48000 sitting ticks hatch every fertile egg; infertile ones stay
        ModGameTests.test("brooding_hatches_three_chicks", helper -> {
            NestBlockEntity nest = nest(helper, 3, 1);
            Chicken hen = sittingHen(helper, nest);
            tick(helper, nest, BroodingMachine.HATCH_TICKS);
            helper.assertValueEqual(helper.getEntities(EntityTypes.CHICKEN).stream().filter(Chicken::isBaby).count(), 3L, "chicks");
            helper.assertValueEqual(nest.eggCount(), 1, "eggs left in nest");
            helper.assertFalse(((RoosterChicken) hen).peckandperch$isBroody(), "hen should stop brooding");
            helper.succeed();
        });

        // eggs crack in three steps while they brood, and look whole again once the chicks hatch
        ModGameTests.test("brooding_cracks_eggs", helper -> {
            NestBlockEntity nest = nest(helper, 3, 1);
            // only the fertile eggs show cracks
            helper.assertValueEqual(helper.getBlockState(NEST).getValue(NestBlock.FERTILE), 3, "fertile eggs shown");
            sittingHen(helper, nest);
            tick(helper, nest, BroodingMachine.HATCH_TICKS / 2);
            helper.assertValueEqual(helper.getBlockState(NEST).getValue(NestBlock.HATCH), 2, "crack stage at half time");
            tick(helper, nest, BroodingMachine.HATCH_TICKS / 2);
            helper.assertValueEqual(helper.getBlockState(NEST).getValue(NestBlock.HATCH), 0, "crack stage after hatching");
            helper.succeed();
        });

        // spec §4: the hen leaves → COOLING; 24000 ticks later the eggs are infertile and the nest is IDLE
        ModGameTests.test("hen_leaves_nest_cools", helper -> {
            NestBlockEntity nest = nest(helper, 3, 0);
            Chicken hen = sittingHen(helper, nest);
            tick(helper, nest, 100);
            helper.assertValueEqual(nest.broodState(), BroodState.BROODY, "state while sitting");
            hen.discard();
            tick(helper, nest, BroodingMachine.BREAK_GRACE_TICKS + 1);
            helper.assertValueEqual(nest.broodState(), BroodState.COOLING, "state after the hen left");
            tick(helper, nest, BroodingMachine.SPOIL_TICKS);
            helper.assertValueEqual(nest.broodState(), BroodState.IDLE, "state after cooling");
            helper.assertValueEqual(nest.fertileCount(), 0, "fertile eggs after cooling");
            helper.assertValueEqual(nest.eggCount(), 3, "eggs after cooling");
            helper.succeed();
        });

        // spec §4: a hopper under a BROODY nest takes infertile eggs only
        ModGameTests.test("hopper_skips_fertile_while_broody", helper -> {
            helper.setBlock(NEST.below(), Blocks.HOPPER);
            NestBlockEntity nest = nest(helper, 3, 1);
            sittingHen(helper, nest);
            tick(helper, nest, 1);
            // 60 ticks is room for the hopper (8-tick cooldown) to empty the nest if it ignored the rule
            helper.runAtTickTime(60, () -> {
                helper.assertValueEqual(nest.broodState(), BroodState.BROODY, "state");
                helper.assertValueEqual(nest.eggCount(), 3, "eggs in nest");
                helper.assertValueEqual(nest.fertileCount(), 3, "fertile eggs in nest");
                helper.succeed();
            });
        });

        // spec §4: taking an egg from a brooding hen gets you pecked (knockback, no damage); infertile eggs come out first
        ModGameTests.test("broody_hen_pecks_player", helper -> {
            NestBlockEntity nest = nest(helper, 3, 1);
            sittingHen(helper, nest);
            tick(helper, nest, 1);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(NEST.east(2))));
            helper.useBlock(NEST, player);
            helper.assertValueEqual(nest.eggCount(), 3, "eggs in nest");
            helper.assertValueEqual(nest.fertileCount(), 3, "fertile eggs in nest");
            helper.assertTrue(player.getInventory().contains(s -> s.is(Items.EGG) && !NestBlockEntity.isFertile(s)), "player gets the infertile egg");
            helper.assertTrue(player.getDeltaMovement().horizontalDistanceSqr() > 0, "player should be knocked back");
            helper.assertValueEqual(player.getHealth(), player.getMaxHealth(), "health");
            helper.succeed();
        });
    }

    static NestBlockEntity nest(GameTestHelper helper, int fertile, int infertile) {
        helper.setBlock(NEST, ModBlocks.NEST.get());
        NestBlockEntity nest = helper.getBlockEntity(NEST, NestBlockEntity.class);
        for (int i = 0; i < infertile; i++) {
            nest.addEgg(new ItemStack(Items.EGG));
        }
        for (int i = 0; i < fertile; i++) {
            ItemStack egg = new ItemStack(Items.EGG);
            egg.set(ModComponents.FERTILE.get(), Unit.INSTANCE);
            nest.addEgg(egg);
        }
        return nest;
    }

    /** A hen without AI sitting on the nest and owning it, as BroodGoal leaves her. */
    static Chicken sittingHen(GameTestHelper helper, NestBlockEntity nest) {
        Chicken hen = helper.spawn(EntityTypes.CHICKEN, Vec3.atBottomCenterOf(NEST).add(0, 0.5, 0));
        hen.setNoAi(true);
        ((RoosterChicken) hen).peckandperch$setRooster(false);
        ((RoosterChicken) hen).peckandperch$setBroody(true);
        helper.assertTrue(nest.tryClaim(hen), "hen should claim the nest");
        return hen;
    }

    static void tick(GameTestHelper helper, NestBlockEntity nest, int ticks) {
        BlockPos pos = helper.absolutePos(NEST);
        for (int i = 0; i < ticks; i++) {
            NestBlockEntity.serverTick(helper.getLevel(), pos, nest.getBlockState(), nest);
        }
    }
}
