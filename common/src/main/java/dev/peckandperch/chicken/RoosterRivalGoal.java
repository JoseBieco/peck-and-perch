package dev.peckandperch.chicken;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/** Spec §6: two adult roosters closer than 6 blocks shove each other (no damage) and the younger walks off to 10. */
public final class RoosterRivalGoal extends Goal {

    private static final int CHECK_INTERVAL = 40;
    private static final double SHOVE = 0.4;
    private static final int TRIES = 10;

    private final Chicken chicken;
    private @Nullable Chicken rival;
    private int cooldown;

    public RoosterRivalGoal(Chicken chicken) {
        this.chicken = chicken;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        // roosters sharing a perch at night leave each other alone
        if (--cooldown > 0 || chicken.isBaby() || !((RoosterChicken) chicken).peckandperch$isRooster()
                || ((RoosterChicken) chicken).peckandperch$isPerched()) {
            return false;
        }
        cooldown = CHECK_INTERVAL;
        RoosterChicken self = (RoosterChicken) chicken;
        rival = chicken.level().getEntitiesOfClass(Chicken.class, chicken.getBoundingBox().inflate(RoosterRules.RIVAL_RADIUS),
                other -> other != chicken && !other.isBaby() && ((RoosterChicken) other).peckandperch$isRooster()
                        && !((RoosterChicken) other).peckandperch$isPerched()
                        && other.distanceTo(chicken) < RoosterRules.RIVAL_RADIUS
                        // only the younger one acts, so each pair is shoved once
                        && RoosterRules.isYounger(self.peckandperch$hatched(), chicken.getId(),
                        ((RoosterChicken) other).peckandperch$hatched(), other.getId())).stream().findFirst().orElse(null);
        return rival != null;
    }

    @Override
    public void start() {
        Vec3 away = chicken.position().subtract(rival.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
        chicken.push(away.x * SHOVE, 0.2, away.z * SHOVE);
        rival.push(-away.x * SHOVE, 0.2, -away.z * SHOVE);
        Vec3 target = retreatTarget(rival.position());
        if (target != null) {
            chicken.getNavigation().moveTo(target.x, target.y, target.z, 1.2);
        }
    }

    /** A random spot away from the rival, preferring one at least {@link RoosterRules#RETREAT_DISTANCE} from it. */
    private @Nullable Vec3 retreatTarget(Vec3 from) {
        Vec3 best = null;
        for (int i = 0; i < TRIES; i++) {
            Vec3 pos = DefaultRandomPos.getPosAway(chicken, 16, 7, from);
            if (pos != null && (best == null || pos.distanceToSqr(from) > best.distanceToSqr(from))) {
                best = pos;
                if (pos.distanceTo(from) >= RoosterRules.RETREAT_DISTANCE) {
                    break;
                }
            }
        }
        return best;
    }

    @Override
    public boolean canContinueToUse() {
        return rival != null && rival.isAlive() && !chicken.getNavigation().isDone()
                && chicken.distanceTo(rival) < RoosterRules.RETREAT_DISTANCE;
    }

    @Override
    public void stop() {
        chicken.getNavigation().stop();
        rival = null;
    }
}
