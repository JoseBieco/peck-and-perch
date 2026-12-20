package dev.peckandperch.coop;

import dev.peckandperch.ModAdvancements;
import dev.peckandperch.platform.Services;
import dev.peckandperch.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/** Extras §4.4: a clipboard on a wall or the floor; a right click opens the read-only coop notebook. */
public class CoopBoardBlock extends FaceAttachedHorizontalDirectionalBlock implements EntityBlock {

    private static final Map<Direction, VoxelShape> WALL = Shapes.rotateHorizontal(Block.box(2, 1, 14, 14, 15, 16));
    private static final VoxelShape FLOOR = Block.box(2, 0, 1, 14, 2, 15);

    public CoopBoardBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FACE, AttachFace.WALL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE);
    }

    /** Wall or floor only: a ceiling spot is refused. */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null && state.getValue(FACE) == AttachFace.CEILING ? null : state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACE) == AttachFace.WALL ? WALL.get(state.getValue(FACING)) : FLOOR;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer) {
            sendNotebook(serverPlayer, pos, true);
        }
        return InteractionResult.SUCCESS;
    }

    /** Surveys the coop and sends the notebook to {@code player}; refused when the player is far or the block is gone. */
    public static void sendNotebook(ServerPlayer player, BlockPos pos, boolean open) {
        if (!(player.level().getBlockEntity(pos) instanceof CoopBoardBlockEntity board)
                || !player.level().getBlockState(pos).is(ModBlocks.COOP_BOARD.get())
                || player.distanceToSqr(Vec3.atCenterOf(pos)) > CoopRefreshPayload.MAX_DISTANCE * CoopRefreshPayload.MAX_DISTANCE) {
            return;
        }
        CoopSnapshot snapshot = CoopSurvey.collect(player.level(), pos);
        if (CoopReport.complete(snapshot)) {
            ModAdvancements.award(player, ModAdvancements.MODEL_COOP);
        }
        Services.PLATFORM.sendToPlayer(player, new CoopNotebookPayload(pos, board.title(), snapshot, open));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoopBoardBlockEntity(pos, state);
    }
}
