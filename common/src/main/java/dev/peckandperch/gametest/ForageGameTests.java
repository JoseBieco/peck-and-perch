package dev.peckandperch.gametest;

import dev.peckandperch.forage.ForageGoal;
import dev.peckandperch.forage.Foraging;
import dev.peckandperch.forage.ForagingChicken;
import dev.peckandperch.forage.WormBait;
import dev.peckandperch.mixin.FishingHookAccessor;
import dev.peckandperch.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

final class ForageGameTests {

    private static final BlockPos GROUND = new BlockPos(5, 1, 5);
    private static final int ROUNDS = 200;

    private ForageGameTests() {
    }

    static void register() {
        // spec §5: each round rolls the foraging loot table, sets a 6000–12000 cooldown and 1 in 20 wears grass to coarse dirt.
        // 200 rounds: P(no item at all) = 0.6^200, P(never worn) = 0.95^200 ≈ 3.5e-5
        ModGameTests.test("forage_finish_drops_loot_and_wears_grass", helper -> {
            helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
            Chicken chicken = helper.spawn(EntityTypes.CHICKEN, GROUND.above());
            chicken.setNoAi(true);
            for (int i = 0; i < ROUNDS; i++) {
                ForageGoal.finish(chicken, helper.getLevel(), helper.absolutePos(GROUND));
            }
            int cooldown = ((ForagingChicken) chicken).peckandperch$getForageCooldown();
            helper.assertTrue(cooldown >= Foraging.COOLDOWN_MIN && cooldown <= Foraging.COOLDOWN_MAX, "cooldown " + cooldown);
            helper.assertTrue(!helper.getEntities(EntityTypes.ITEM).isEmpty(), "foraging should drop something in " + ROUNDS + " rounds");
            helper.assertBlockPresent(Blocks.COARSE_DIRT, GROUND);
            helper.succeed();
        });

        // spec §3: a worm in the off hand adds one Lure level when casting, and one is used per fish caught
        ModGameTests.test("worm_baits_fishing", helper -> {
            Player player = helper.makeMockServerPlayer(GameType.SURVIVAL);
            player.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(5.5, 1, 5.5)));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FISHING_ROD));
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.WORM.get(), 2));
            player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            FishingHook hook = player.fishing;
            helper.assertTrue(hook != null, "rod should cast a hook");
            helper.assertValueEqual(((FishingHookAccessor) hook).peckandperch$getLureSpeed(), WormBait.LURE_LEVEL_TICKS, "lure speed");
            ((FishingHookAccessor) hook).peckandperch$setNibble(20);
            hook.retrieve(player.getMainHandItem());
            helper.assertValueEqual(player.getOffhandItem().getCount(), 1, "worms left after a catch");
            helper.succeed();
        });

        // spec §3: feeding a worm to a chick speeds up its growth like seeds
        ModGameTests.test("worm_grows_chick", helper -> {
            Chicken chick = helper.spawn(EntityTypes.CHICKEN, new BlockPos(5, 1, 5));
            chick.setNoAi(true);
            chick.setAge(-24000);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WORM.get(), 2));
            player.interactOn(chick, InteractionHand.MAIN_HAND, chick.position());
            helper.assertTrue(chick.getAge() > -24000, "chick should grow, age " + chick.getAge());
            helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "worms left");
            helper.succeed();
        });
    }
}
