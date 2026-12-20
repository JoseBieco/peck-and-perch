package dev.peckandperch.nest;

import dev.peckandperch.registry.ModPoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

/**
 * Extras §3.1: at night a fox raids a nest nobody is sitting on and carries one egg off in its
 * mouth, the vanilla way foxes hold items. A coop the fox cannot path into stops it on its own.
 */
public class FoxStealEggGoal extends Goal {

    public static final int PRIORITY = 10;
    public static final int SEARCH_RADIUS = 16;
    private static final int SEARCH_INTERVAL = 200;
    private static final double REACH = 1.5;
    private static final int GIVE_UP_TICKS = 600;
    private static final int REPATH_INTERVAL = 20;

    private final Fox fox;
    private @Nullable BlockPos nest;
    private int cooldown;
    private int walkTicks;

    public FoxStealEggGoal(Fox fox) {
        this.fox = fox;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        cooldown = SEARCH_INTERVAL + fox.getRandom().nextInt(SEARCH_INTERVAL / 10);
        if (!wantsEggs() || !(fox.level() instanceof ServerLevel level)) {
            return false;
        }
        nest = findNest(level);
        return nest != null;
    }

    @Override
    public boolean canContinueToUse() {
        return nest != null && walkTicks < GIVE_UP_TICKS && wantsEggs() && raidable(nest);
    }

    @Override
    public void start() {
        walkTicks = 0;
        moveToNest();
    }

    @Override
    public void stop() {
        nest = null;
        fox.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (nest == null) {
            return;
        }
        fox.getLookControl().setLookAt(Vec3.atCenterOf(nest));
        if (fox.position().closerThan(Vec3.atBottomCenterOf(nest), REACH)
                && fox.level().getBlockEntity(nest) instanceof NestBlockEntity entity) {
            ItemStack egg = entity.takeRandomEgg(fox.getRandom());
            if (!egg.isEmpty()) {
                fox.setItemSlot(EquipmentSlot.MAINHAND, egg);
                fox.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            }
            nest = null;
            return;
        }
        if (++walkTicks % REPATH_INTERVAL == 0 && fox.getNavigation().isDone()) {
            moveToNest();
        }
    }

    private void moveToNest() {
        if (nest != null) {
            fox.getNavigation().moveTo(nest.getX() + 0.5, nest.getY(), nest.getZ() + 0.5, 1.0);
        }
    }

    private boolean wantsEggs() {
        return !fox.isSleeping() && !fox.level().isBrightOutside() && fox.getTarget() == null
                && fox.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
    }

    private boolean raidable(BlockPos pos) {
        return fox.level().getBlockEntity(pos) instanceof NestBlockEntity entity && entity.eggCount() > 0 && entity.sittingHen(fox.level()) == null;
    }

    private @Nullable BlockPos findNest(ServerLevel level) {
        return level.getPoiManager()
                .getInRange(type -> type.is(ModPoiTypes.NEST), fox.blockPosition(), SEARCH_RADIUS, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(this::raidable)
                .min(Comparator.comparingDouble(pos -> pos.distSqr(fox.blockPosition())))
                .orElse(null);
    }
}
