package dev.peckandperch.forage;

import dev.peckandperch.Constants;
import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.nest.NestingChicken;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/**
 * Spec §5: an adult chicken standing on a forageable block in daylight sometimes stops and scratches
 * the ground for {@link Foraging#DURATION_TICKS}, then rolls {@code peckandperch:gameplay/foraging}.
 */
public class ForageGoal extends Goal {

    /** Entity event the client turns into the {@code peck} animation; vanilla uses ids up to 72. */
    public static final byte PECK_EVENT = 100;
    public static final TagKey<Block> FORAGEABLE = TagKey.create(Registries.BLOCK, Constants.id("forageable"));
    public static final ResourceKey<LootTable> FORAGING_LOOT = ResourceKey.create(Registries.LOOT_TABLE, Constants.id("gameplay/foraging"));
    private static final int PARTICLE_INTERVAL = 4;

    private final Chicken chicken;
    private @Nullable BlockPos ground;
    private int ticks;

    public ForageGoal(Chicken chicken) {
        this.chicken = chicken;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return ((ForagingChicken) chicken).peckandperch$getForageCooldown() <= 0
                && !chicken.isBaby() && chicken.onGround() && chicken.level().isBrightOutside()
                && !((RoosterChicken) chicken).peckandperch$isBroody()
                && ((NestingChicken) chicken).peckandperch$getPendingEgg().isEmpty()
                && isForageable(chicken.level(), chicken.blockPosition().below())
                && chicken.getRandom().nextInt(Foraging.START_CHANCE) == 0;
    }

    @Override
    public void start() {
        ticks = 0;
        ground = chicken.blockPosition().below();
        chicken.getNavigation().stop();
        chicken.level().broadcastEntityEvent(chicken, PECK_EVENT);
    }

    @Override
    public boolean canContinueToUse() {
        // pushed off, or the block was broken: the round ends without loot
        return ground != null && ticks < Foraging.DURATION_TICKS && chicken.onGround()
                && chicken.blockPosition().below().equals(ground) && isForageable(chicken.level(), ground);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (ground == null) {
            return;
        }
        ticks++;
        chicken.getLookControl().setLookAt(ground.getX() + 0.5, ground.getY() + 1.0, ground.getZ() + 0.5);
        if (ticks % PARTICLE_INTERVAL == 0 && chicken.level() instanceof ServerLevel level) {
            BlockState state = level.getBlockState(ground);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    chicken.getX(), ground.getY() + 1.0, chicken.getZ(), 4, 0.15, 0.0, 0.15, 0.05);
        }
    }

    @Override
    public void stop() {
        if (ground != null && ticks >= Foraging.DURATION_TICKS && chicken.level() instanceof ServerLevel level) {
            finish(chicken, level, ground);
        }
        ground = null;
    }

    /** The end of a round: loot, cooldown and maybe wear the grass. */
    public static void finish(Chicken chicken, ServerLevel level, BlockPos ground) {
        chicken.dropFromGiftLootTable(level, FORAGING_LOOT, chicken::spawnAtLocation);
        ((ForagingChicken) chicken).peckandperch$setForageCooldown(Foraging.cooldown(chicken.getRandom()::nextInt));
        if (level.getBlockState(ground).is(Blocks.GRASS_BLOCK) && level.getGameRules().get(GameRules.MOB_GRIEFING)
                && chicken.getRandom().nextInt(Foraging.WEAR_CHANCE) == 0) {
            level.setBlockAndUpdate(ground, Blocks.COARSE_DIRT.defaultBlockState());
        }
    }

    private static boolean isForageable(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(FORAGEABLE);
    }
}
