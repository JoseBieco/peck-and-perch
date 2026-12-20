package dev.peckandperch.chicken;

import dev.peckandperch.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.wolf.Wolf;

/** Extras §3.2: a chicken that sees a predator cries out, and every chicken around panics. */
public final class AlarmCall {

    public static final double SIGHT_RADIUS = 10;
    public static final double HEARING_RADIUS = 16;
    public static final int COOLDOWN = 200;
    public static final int PANIC_TICKS = 100;
    public static final int CHECK_INTERVAL = 20;

    private AlarmCall() {
    }

    public static boolean isPredator(Entity entity) {
        return entity instanceof Fox || entity instanceof Ocelot
                || entity instanceof Wolf wolf && wolf.isAngry()
                || entity instanceof Cat cat && !cat.isTame();
    }

    /** Returns whether the chicken saw a predator and raised the alarm. */
    public static boolean tryRaise(Chicken chicken) {
        boolean seen = !chicken.level().getEntitiesOfClass(Mob.class, chicken.getBoundingBox().inflate(SIGHT_RADIUS),
                mob -> isPredator(mob) && mob.distanceToSqr(chicken) <= SIGHT_RADIUS * SIGHT_RADIUS && chicken.hasLineOfSight(mob)).isEmpty();
        if (!seen) {
            return false;
        }
        chicken.level().playSound(null, chicken.getX(), chicken.getY(), chicken.getZ(), ModSounds.CHICKEN_ALARM.get(), SoundSource.NEUTRAL,
                1.0F, 1.0F);
        for (Chicken other : chicken.level().getEntitiesOfClass(Chicken.class, chicken.getBoundingBox().inflate(HEARING_RADIUS),
                c -> c.distanceToSqr(chicken) <= HEARING_RADIUS * HEARING_RADIUS)) {
            ((AlarmChicken) other).peckandperch$alarm(PANIC_TICKS);
        }
        return true;
    }
}
