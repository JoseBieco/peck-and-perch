package dev.peckandperch.coop;

import dev.peckandperch.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Portinhola §3–§4: a full block for everything except the chickens of the tag, which walk through it while open.
 * Pathfinding gets the same answer from {@code PathfindingContextMixin}. Opens at dawn and closes at 13000 on a
 * scheduled tick; redstone and right-click override the clock.
 */
public class CoopDoorBlock extends Block {

    public static final TagKey<EntityType<?>> PASSES = TagKey.create(Registries.ENTITY_TYPE, Constants.id("passes_coop_door"));
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty MANUAL = BooleanProperty.create("manual");
    /** The phase the door last saw: a manual override ends when it changes. */
    public static final BooleanProperty NIGHT = BooleanProperty.create("night");
    /** Fence height, as the chicken wire beside it: a full block is low enough for a chicken to jump onto. */
    private static final VoxelShape BLOCKING = Shapes.box(0, 0, 0, 1, 1.5, 1);

    public CoopDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, true)
                .setValue(POWERED, false).setValue(MANUAL, false).setValue(NIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, MANUAL, NIGHT);
    }

    public static boolean passes(@Nullable Entity entity, BlockState state) {
        return entity != null && CoopDoorRules.passes(entity.typeHolder().is(PASSES), entity.isVehicle(), state.getValue(OPEN));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Entity entity = context instanceof EntityCollisionContext e ? e.getEntity() : null;
        return passes(entity, state) ? Shapes.empty() : BLOCKING;
    }

    // a full block for fences, walls and wire joining its sides; the collision shape is taller
    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    private static boolean hasDayCycle(Level level) {
        return !level.dimensionType().hasFixedTime();
    }

    /** The state the clock, redstone and manual flag ask for, with {@code night} brought up to date. */
    private static BlockState decide(Level level, BlockState state) {
        boolean cycle = hasDayCycle(level);
        long time = level.getDefaultClockTime();
        boolean night = cycle ? CoopDoorRules.night(time) : state.getValue(NIGHT);
        boolean manual = CoopDoorRules.manualAfter(state.getValue(MANUAL), state.getValue(NIGHT), night);
        boolean open = CoopDoorRules.open(time, cycle, state.getValue(POWERED), manual, state.getValue(OPEN));
        return state.setValue(NIGHT, night).setValue(MANUAL, manual).setValue(OPEN, open);
    }

    private static void apply(Level level, BlockPos pos, BlockState old, BlockState next, @Nullable Player player) {
        if (next.getValue(OPEN) != old.getValue(OPEN)) {
            playSound(level, pos, next.getValue(OPEN), player);
        }
        if (next != old) {
            level.setBlock(pos, next, Block.UPDATE_CLIENTS);
        }
    }

    private static void playSound(Level level, BlockPos pos, boolean opening, @Nullable Player player) {
        // the wooden trapdoor's sounds (and subtitles), a little deeper
        level.playSound(player, pos, opening ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.75F);
        level.gameEvent(player, opening ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(POWERED, level.hasNeighborSignal(context.getClickedPos()))
                .setValue(NIGHT, CoopDoorRules.night(level.getDefaultClockTime()));
        return decide(level, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) {
            // also catches /setblock and structures, which skip getStateForPlacement
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        apply(level, pos, state, decide(level, state), null);
        if (hasDayCycle(level)) {
            level.scheduleTick(pos, this, CoopDoorRules.ticksToNextCheck(level.getDefaultClockTime()));
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide()) {
            return;
        }
        boolean signal = level.hasNeighborSignal(pos);
        if (signal == state.getValue(POWERED)) {
            return;
        }
        BlockState next = state.setValue(POWERED, signal);
        if (!signal) {
            next = next.setValue(MANUAL, false); // back to the clock
        }
        apply(level, pos, state, decide(level, next), null);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(POWERED)) {
            return InteractionResult.PASS;
        }
        apply(level, pos, state, state.setValue(OPEN, !state.getValue(OPEN)).setValue(MANUAL, true), player);
        return InteractionResult.SUCCESS;
    }
}
