package dev.peckandperch.nest;

import dev.peckandperch.registry.ModComponents;
import dev.peckandperch.Constants;
import dev.peckandperch.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Holds up to {@link #SLOTS} eggs, one per slot. */
public class NestBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final int SLOTS = 4;
    public static final TagKey<Item> NEST_EGGS = TagKey.create(Registries.ITEM, Constants.id("nest_eggs"));
    private static final int[] ALL_SLOTS = {0, 1, 2, 3};
    private static final int[] NO_SLOTS = {};

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    public NestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NEST.get(), pos, state);
    }

    public static boolean isFertile(ItemStack stack) {
        return stack.has(ModComponents.FERTILE.get());
    }

    public static boolean isNestEgg(ItemStack stack) {
        return stack.is(NEST_EGGS);
    }

    public int eggCount() {
        int count = 0;
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public boolean isFull() {
        return eggCount() >= SLOTS;
    }

    /** Stores one egg from {@code egg} (the caller shrinks its own stack). */
    public boolean addEgg(ItemStack egg) {
        if (!isNestEgg(egg)) {
            return false;
        }
        for (int i = 0; i < SLOTS; i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, egg.copyWithCount(1));
                setChanged();
                return true;
            }
        }
        return false;
    }

    /** Removes and returns one egg, or {@link ItemStack#EMPTY}. */
    public ItemStack takeEgg() {
        for (int i = SLOTS - 1; i >= 0; i--) {
            if (!items.get(i).isEmpty()) {
                return removeItemNoUpdate(i);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            int eggs = eggCount();
            if (state.hasProperty(NestBlock.EGGS) && state.getValue(NestBlock.EGGS) != eggs) {
                level.setBlock(worldPosition, state.setValue(NestBlock.EGGS, eggs), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    // --- Container ---

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return eggCount() == 0;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, count);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = ContainerHelper.takeItem(items, slot);
        setChanged();
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    // --- WorldlyContainer: hoppers only ever pull from below ---

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? ALL_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return NestHopperRule.canInsert();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        // shortcut: no fertility or brooding until milestone 3, so every egg counts as infertile in an IDLE nest
        return side == Direction.DOWN && NestHopperRule.canExtract(BroodState.IDLE, false);
    }
}
