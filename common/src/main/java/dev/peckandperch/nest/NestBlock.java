package dev.peckandperch.nest;

import dev.peckandperch.registry.ModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.entity.animal.chicken.Chicken;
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
    /** Cracks on the eggs while they brood, so players can see the progress. */
    public static final IntegerProperty HATCH = IntegerProperty.create("hatch", 0, BroodingMachine.CRACK_STAGES);
    /** How many of the eggs are fertile: only those show the cracks. */
    public static final IntegerProperty FERTILE = IntegerProperty.create("fertile", 0, NestBlockEntity.SLOTS);
    /** Top of the nest, where a brooding hen sits. */
    public static final double HEIGHT = 0.5;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 8, 15);
    private static final double PECK_STRENGTH = 0.4;

    public NestBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(EGGS, 0).setValue(HATCH, 0).setValue(FERTILE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EGGS, HATCH, FERTILE);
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

    /** Empty hand: take one egg; a brooding hen pecks you for it (knockback, no damage), spec §4. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof NestBlockEntity nest) || nest.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            Chicken hen = nest.sittingHen(level);
            if (hen != null) {
                player.knockback(PECK_STRENGTH, hen.getX() - player.getX(), hen.getZ() - player.getZ(), level.damageSources().mobAttack(hen), 0.0F);
                hen.playAmbientSound();
            }
            ItemStack egg = nest.takeEgg();
            if (!player.getInventory().add(egg)) {
                popResource(level, pos, egg);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.NEST.get(), NestBlockEntity::serverTick);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NestBlockEntity(pos, state);
    }
}
