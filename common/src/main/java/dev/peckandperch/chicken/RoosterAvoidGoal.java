package dev.peckandperch.chicken;

import dev.peckandperch.nest.FoxStealEggGoal;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;

/** Spec §6: foxes and ocelots keep 8 blocks away from adult roosters. */
public final class RoosterAvoidGoal extends AvoidEntityGoal<Chicken> {

    /** Same slot as the fox's vanilla wolf avoidance, ahead of both predators' attack goals. */
    private static final int PRIORITY = 4;

    private RoosterAvoidGoal(PathfinderMob mob, double walkSpeed, double sprintSpeed) {
        super(mob, Chicken.class, RoosterRules.PREDATOR_AVOID_RADIUS, walkSpeed, sprintSpeed,
                chicken -> !chicken.isBaby() && ((RoosterChicken) chicken).peckandperch$isRooster());
    }

    /** Called when any entity joins a server level; speeds copied from each mob's own vanilla avoid goals. */
    public static void onEntityJoin(Entity entity) {
        if (entity instanceof Fox fox) {
            fox.getGoalSelector().addGoal(PRIORITY, new RoosterAvoidGoal(fox, 1.6, 1.4));
            fox.getGoalSelector().addGoal(FoxStealEggGoal.PRIORITY, new FoxStealEggGoal(fox));
        } else if (entity instanceof Ocelot ocelot) {
            ocelot.getGoalSelector().addGoal(PRIORITY, new RoosterAvoidGoal(ocelot, 0.8, 1.33));
        }
    }
}
