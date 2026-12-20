package dev.peckandperch.gametest;

import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.perch.PerchSeats;
import dev.peckandperch.registry.ModBlocks;
import dev.peckandperch.registry.ModPoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

final class PerchGameTests {

    private static void perchAtNight(String name) {
        ModGameTests.test(name, helper -> {
            helper.setBlock(PERCH, ModBlocks.PERCH.get());
            helper.setBlock(FENCE, Blocks.OAK_FENCE);
            List<Chicken> chickens = List.of(adult(helper, 2, 3), adult(helper, 4, 3), adult(helper, 5, 7), adult(helper, 6, 3));
            helper.setTime(NIGHT);
            BlockPos fence = helper.absolutePos(FENCE);
            helper.startSequence()
                    .thenWaitUntil(() -> {
                        List<Chicken> onPerch = chickens.stream().filter(c -> perched(c) && c.getY() == helper.absolutePos(PERCH).getY() + PerchSeats.BAR_TOP).toList();
                        List<Chicken> onFence = chickens.stream().filter(c -> perched(c) && c.blockPosition().below().equals(fence)).toList();
                        helper.assertValueEqual(onPerch.size(), 3, "chickens on the perch " + chickens.stream().map(c -> helper.relativePos(c.blockPosition()) + "/" + String.format("%.3f", c.getY() - helper.absolutePos(PERCH).getY()) + "/" + perched(c)).toList());
                        helper.assertValueEqual(onFence.size(), 1, "chickens on the fence " + chickens.stream().map(c -> helper.relativePos(c.blockPosition()) + "/" + perched(c)).toList());
                        helper.assertValueEqual(freePerches(helper), 0L, "perches with a free ticket");
                    })
                    .thenExecute(() -> helper.setTime(DAY))
                    .thenWaitUntil(() -> {
                        helper.assertTrue(chickens.stream().noneMatch(PerchGameTests::perched), "chickens leave the perch at dawn");
                        helper.assertValueEqual(freePerches(helper), 1L, "perch tickets given back");
                    })
                    .thenExecute(() -> {
                        // the test area outlives the test: its perch, fence and chickens would draw later tests' chickens away
                        chickens.forEach(Chicken::discard);
                        helper.setBlock(PERCH, Blocks.AIR);
                        helper.setBlock(FENCE, Blocks.AIR);
                    })
                    .thenSucceed();
        });
    }

    private static final BlockPos PERCH = new BlockPos(3, 1, 5);
    private static final BlockPos FENCE = new BlockPos(8, 1, 5);
    private static final long NIGHT = 18000;
    private static final long DAY = 6000;

    private PerchGameTests() {
    }

    static void register() {
        // spec §7: at night three chickens take the three perch seats (3 POI tickets); a fourth stands on a fence top
        // own environment (peckandperch:perch_night): loose chickens from other tests would take the seats
        perchAtNight("chickens_perch_at_night");

        // spec §7/§10: a perched chicken is not a target for foxes or ocelots
        ModGameTests.test("perched_chicken_ignored_by_fox_and_ocelot", helper -> {
            Chicken chicken = adult(helper, 5, 5);
            chicken.setNoAi(true);
            Mob fox = helper.spawn(EntityTypes.FOX, new BlockPos(3, 1, 5), EntitySpawnReason.NATURAL);
            Mob ocelot = helper.spawn(EntityTypes.OCELOT, new BlockPos(7, 1, 5), EntitySpawnReason.NATURAL);
            TargetingConditions combat = TargetingConditions.forCombat();
            helper.assertTrue(combat.test(helper.getLevel(), fox, chicken), "a chicken on the ground is fair game");
            ((RoosterChicken) chicken).peckandperch$setPerched(true);
            helper.assertFalse(combat.test(helper.getLevel(), fox, chicken), "fox must not target a perched chicken");
            helper.assertFalse(combat.test(helper.getLevel(), ocelot, chicken), "ocelot must not target a perched chicken");
            helper.startSequence()
                    .thenExecuteFor(200, () -> helper.assertValueEqual(chicken.getHealth(), chicken.getMaxHealth(), "perched chicken health"))
                    .thenSucceed();
        });
    }

    private static Chicken adult(GameTestHelper helper, int x, int z) {
        Chicken chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(x, 1, z));
        ((RoosterChicken) chicken).peckandperch$setRooster(false);
        return chicken;
    }

    private static boolean perched(Chicken chicken) {
        return ((RoosterChicken) chicken).peckandperch$isPerched();
    }

    private static long freePerches(GameTestHelper helper) {
        return helper.getLevel().getPoiManager().getInRange(type -> type.is(ModPoiTypes.PERCH), helper.absolutePos(PERCH), 1, PoiManager.Occupancy.HAS_SPACE).count();
    }
}
