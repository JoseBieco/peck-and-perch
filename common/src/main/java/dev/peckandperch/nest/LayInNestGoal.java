package dev.peckandperch.nest;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Walks a chicken carrying an egg to its reserved nest, or gives up after {@link NestLaying#GIVE_UP_TICKS}. */
public class LayInNestGoal extends Goal {

    private static final double REACH = 1.5;
    private final Chicken chicken;
    private int ticks;

    public LayInNestGoal(Chicken chicken) {
        this.chicken = chicken;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return !((NestingChicken) chicken).peckandperch$getPendingEgg().isEmpty();
    }

    @Override
    public void start() {
        ticks = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (!(chicken.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos nest = ((NestingChicken) chicken).peckandperch$getTargetNest();
        if (nest == null || !NestLaying.hasRoom(level, nest) || ++ticks > NestLaying.GIVE_UP_TICKS) {
            NestLaying.giveUp(chicken, level);
            return;
        }
        if (chicken.position().closerThan(Vec3.atBottomCenterOf(nest), REACH)) {
            if (!NestLaying.deposit(chicken, level)) {
                NestLaying.giveUp(chicken, level);
            }
        } else if (chicken.getNavigation().isDone()) {
            chicken.getNavigation().moveTo(nest.getX() + 0.5, nest.getY(), nest.getZ() + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        // pushed off by a higher-priority goal (panic, breeding...): keep the egg and resume later
        chicken.getNavigation().stop();
    }
}
