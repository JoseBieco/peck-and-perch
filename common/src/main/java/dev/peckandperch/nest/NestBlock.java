package dev.peckandperch.nest;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class NestBlock extends BaseEntityBlock {

    // shortcut: eggs render white whatever their variant; per-variant colours need a block entity renderer, revisit in milestone 7
    public static final IntegerProperty EGGS = IntegerProperty.create("eggs", 0, NestBlockEntity.SLOTS);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 8, 15);

    public NestBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(EGGS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EGGS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Egg in hand: put one in the nest. Any other item: behave as if the nest were not there. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!NestBlockEntity.isNestEgg(stack) || !(level.getBlockEntity(pos) instanceof NestBlockEntity nest) || nest.isFull()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            nest.addEgg(stack);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.CHICKEN_EGG, SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Empty hand: take one egg. (The brooding hen's peck arrives with milestone 3.) */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof NestBlockEntity nest) || nest.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            ItemStack egg = nest.takeEgg();
            if (!player.getInventory().add(egg)) {
                popResource(level, pos, egg);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NestBlockEntity(pos, state);
    }
}
