package dev.peckandperch.perch;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** Spec §3/§7: a wooden bar on two posts with three seats; the bar spans the block across its facing. */
public class PerchBlock extends HorizontalDirectionalBlock {

    // defined facing north: bar along X, matching docs/blockbench/perch.bbmodel
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(
            Block.box(1, 0, 6, 4, 1, 10),
            Block.box(12, 0, 6, 15, 1, 10),
            Block.box(1.5, 1, 7, 3.5, 11, 9),
            Block.box(12.5, 1, 7, 14.5, 11, 9),
            Block.box(0, 11, 7, 16, 13, 9)));

    public PerchBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** World position of seat {@code index} on the perch at {@code pos}. */
    public static Vec3 seat(BlockState state, BlockPos pos, int index) {
        double[] offset = PerchSeats.seat(state.getValue(FACING).getAxis() == Direction.Axis.Z, index);
        return new Vec3(pos.getX() + offset[0], pos.getY() + offset[1], pos.getZ() + offset[2]);
    }
}
