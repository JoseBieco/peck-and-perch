package dev.peckandperch.coop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Extras §4.3: a see-through barrier as good as a fence. Connects like iron bars, and also to
 * fences and fence gates; collision is 1.5 blocks tall so no mob hops over it.
 */
public class ChickenWireBlock extends IronBarsBlock {

    private static final double FENCE_HEIGHT = 1.5;
    private final Map<BlockState, VoxelShape> collisionShapes = new ConcurrentHashMap<>();

    public ChickenWireBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbourPos = context.getClickedPos().relative(side);
            BlockState neighbour = context.getLevel().getBlockState(neighbourPos);
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), connects(neighbour, context.getLevel(), neighbourPos, side));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour,
                                     BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        BlockState updated = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        return directionToNeighbour.getAxis().isHorizontal()
                ? updated.setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), connects(neighbourState, level, neighbourPos, directionToNeighbour))
                : updated;
    }

    private boolean connects(BlockState neighbour, BlockGetter level, BlockPos neighbourPos, Direction towards) {
        return attachsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, towards.getOpposite()))
                || neighbour.is(BlockTags.FENCES)
                || neighbour.getBlock() instanceof FenceGateBlock && FenceGateBlock.connectsToDirection(neighbour, towards);
    }

    /** The bars' own shape, stretched from 1 to 1.5 blocks high. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return collisionShapes.computeIfAbsent(state, s -> super.getCollisionShape(s, level, pos, context).toAabbs().stream()
                .map(box -> Shapes.box(box.minX, box.minY, box.minZ, box.maxX, FENCE_HEIGHT, box.maxZ))
                .reduce(Shapes.empty(), Shapes::or));
    }
}
