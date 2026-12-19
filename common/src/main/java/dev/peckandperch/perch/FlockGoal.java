package dev.peckandperch.perch;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

/** Spec §6 "Bando": a chicken with no other chicken within 3 blocks walks to the nearest one within 16. Not boids. */
public class FlockGoal extends Goal {

    static final double ALONE_RADIUS = 3.0;
    static final double SEEK_RADIUS = 16.0;
    private static final int MIN_INTERVAL = 60;
    private static final int MAX_INTERVAL = 100;

    private final Chicken chicken;
    private @Nullable Chicken target;
    private int cooldown;

    public FlockGoal(Chicken chicken) {
        this.chicken = chicken;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (--cooldown > 0) {
            return false;
        }
        cooldown = MIN_INTERVAL + chicken.getRandom().nextInt(MAX_INTERVAL - MIN_INTERVAL + 1);
        Chicken nearest = chicken.level().getEntitiesOfClass(Chicken.class, chicken.getBoundingBox().inflate(SEEK_RADIUS),
                        other -> other != chicken && other.isAlive() && chicken.distanceToSqr(other) <= SEEK_RADIUS * SEEK_RADIUS)
                .stream().min(Comparator.comparingDouble(chicken::distanceToSqr)).orElse(null);
        if (nearest == null || chicken.distanceToSqr(nearest) <= ALONE_RADIUS * ALONE_RADIUS) {
            return false;
        }
        target = nearest;
        return true;
    }

    @Override
    public void start() {
        if (target != null) {
            chicken.getNavigation().moveTo(target, 1.0);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && target.isAlive() && !chicken.getNavigation().isDone()
                && chicken.distanceToSqr(target) > ALONE_RADIUS * ALONE_RADIUS;
    }

    @Override
    public void stop() {
        target = null;
        chicken.getNavigation().stop();
    }
}
