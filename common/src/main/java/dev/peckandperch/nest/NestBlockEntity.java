package dev.peckandperch.nest;

import dev.peckandperch.ModAdvancements;
import dev.peckandperch.chicken.RoosterChicken;
import com.mojang.serialization.Codec;
import dev.peckandperch.registry.ModComponents;
import dev.peckandperch.registry.ModItems;
import dev.peckandperch.Constants;
import dev.peckandperch.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.LongStream;

/** Holds up to {@link #SLOTS} eggs, one per slot. */
public class NestBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final int SLOTS = 4;
    public static final TagKey<Item> NEST_EGGS = TagKey.create(Registries.ITEM, Constants.id("nest_eggs"));
    private static final int[] ALL_SLOTS = {0, 1, 2, 3};
    private static final int[] NO_SLOTS = {};

    private static final String BROOD_STATE = "peckandperch:brood_state";
    private static final String BROOD_PROGRESS = "peckandperch:brood_progress";
    private static final String BROOD_ABSENT = "peckandperch:brood_absent";
    private static final String BROODY_HEN = "peckandperch:broody_hen";
    private static final String LAID_AT = "peckandperch:laid_at";
    private static final int ROT_CHECK_INTERVAL = 20;
    /** Laid-at time is unknown (an egg from before this was saved): the next check starts its clock. */
    private static final long UNKNOWN = -1;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private BroodingMachine machine = new BroodingMachine();
    private @Nullable UUID broodyHen;
    /** Game time each slot's egg came into the nest: it counts on while the chunk is unloaded, and costs nothing per tick. */
    private final long[] laidAt = {UNKNOWN, UNKNOWN, UNKNOWN, UNKNOWN};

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

    public int fertileCount() {
        int count = 0;
        for (ItemStack stack : items) {
            if (isFertile(stack)) {
                count++;
            }
        }
        return count;
    }

    /** Ticks of brooding so far, out of {@link BroodingMachine#HATCH_TICKS}. */
    public int broodProgress() {
        return machine.progress();
    }

    public BroodState broodState() {
        return machine.state();
    }

    /** A hen takes the nest when nobody owns it, or keeps it when she already does. */
    public boolean tryClaim(Chicken hen) {
        if (broodyHen != null && !broodyHen.equals(hen.getUUID())) {
            return false;
        }
        broodyHen = hen.getUUID();
        setChanged();
        return true;
    }

    public boolean isUnclaimed() {
        return broodyHen == null;
    }

    public boolean isOwnedBy(Chicken hen) {
        return hen.getUUID().equals(broodyHen);
    }

    /** The owner, when she is alive, brooding and sitting on this nest. */
    public @Nullable Chicken sittingHen(Level level) {
        if (broodyHen == null || !(level.getEntity(broodyHen) instanceof Chicken hen) || !hen.isAlive()
                || !((RoosterChicken) hen).peckandperch$isBroody()) {
            return null;
        }
        Vec3 seat = Vec3.atBottomCenterOf(worldPosition).add(0, NestBlock.HEIGHT, 0);
        return hen.position().subtract(seat).horizontalDistanceSqr() <= 1.0
                && Math.abs(hen.getY() - seat.y) <= 1.0 ? hen : null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, NestBlockEntity nest) {
        if (level.getGameTime() % ROT_CHECK_INTERVAL == 0) {
            nest.rot(level.getGameTime());
        }
        if (nest.machine.state() == BroodState.IDLE && nest.broodyHen == null && nest.fertileCount() == 0) {
            return;
        }
        if (nest.broodyHen != null && !(level.getEntity(nest.broodyHen) instanceof Chicken hen && hen.isAlive())) {
            nest.broodyHen = null; // owner died or is gone: another hen may claim the nest
        }
        Chicken sitting = nest.sittingHen(level);
        switch (nest.machine.tick(sitting != null, nest.fertileCount())) {
            case HATCH -> nest.hatch((ServerLevel) level, sitting);
            case SPOIL -> nest.spoil();
            case NONE -> { }
        }
        int stage = nest.machine.state() == BroodState.IDLE ? 0 : BroodingMachine.crackStage(nest.machine.progress());
        BlockState current = level.getBlockState(pos);
        if (current.hasProperty(NestBlock.HATCH) && current.getValue(NestBlock.HATCH) != stage) {
            level.setBlock(pos, current.setValue(NestBlock.HATCH, stage), Block.UPDATE_CLIENTS);
        }
        nest.setChanged();
    }

    /** Spec §4: every fertile egg becomes a chick of the egg's variant; infertile ones stay. */
    private void hatch(ServerLevel level, @Nullable Chicken hen) {
        Vec3 seat = Vec3.atBottomCenterOf(worldPosition).add(0, NestBlock.HEIGHT, 0);
        boolean hatched = false;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack egg = items.get(i);
            if (!isFertile(egg)) {
                continue;
            }
            Chicken chick = EntityTypes.CHICKEN.create(level, EntitySpawnReason.BREEDING);
            if (chick != null) {
                chick.setAge(AgeableMob.BABY_START_AGE);
                chick.snapTo(seat.x, seat.y, seat.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
                Optional.ofNullable(egg.get(DataComponents.CHICKEN_VARIANT)).ifPresent(chick::setVariant);
                level.addFreshEntity(chick);
                hatched = true;
            }
            items.set(i, ItemStack.EMPTY);
        }
        if (hatched) {
            ModAdvancements.awardNearby(level, seat, ModAdvancements.NEST_RADIUS, ModAdvancements.WHICH_CAME_FIRST);
        }
        if (hen != null) {
            ((RoosterChicken) hen).peckandperch$setBroody(false);
        }
        broodyHen = null;
    }

    /** Turns due infertile eggs rotten; runs every 20 ticks, public so GameTests can jump ahead in time. */
    public void rot(long now) {
        boolean changed = false;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack egg = items.get(i);
            if (egg.isEmpty() || egg.is(ModItems.ROTTEN_EGG.get())) {
                continue;
            }
            if (laidAt[i] == UNKNOWN) {
                laidAt[i] = now;
                changed = true;
            } else if (EggRot.shouldRot(isFertile(egg), laidAt[i], now)) {
                items.set(i, new ItemStack(ModItems.ROTTEN_EGG.get()));
                changed = true;
            }
        }
        if (changed) {
            setChanged();
        }
    }

    private void spoil() {
        for (ItemStack egg : items) {
            egg.remove(ModComponents.FERTILE.get());
        }
        broodyHen = null;
    }

    /** Stores one egg from {@code egg} (the caller shrinks its own stack). */
    public boolean addEgg(ItemStack egg) {
        if (!isNestEgg(egg)) {
            return false;
        }
        for (int i = 0; i < SLOTS; i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, egg.copyWithCount(1));
                laidAt[i] = level != null ? level.getGameTime() : UNKNOWN;
                setChanged();
                return true;
            }
        }
        return false;
    }

    /** Removes and returns one egg, infertile ones first, or {@link ItemStack#EMPTY}. */
    public ItemStack takeEgg() {
        for (int i = SLOTS - 1; i >= 0; i--) {
            if (!items.get(i).isEmpty() && !isFertile(items.get(i))) {
                return removeItemNoUpdate(i);
            }
        }
        for (int i = SLOTS - 1; i >= 0; i--) {
            if (!items.get(i).isEmpty()) {
                return removeItemNoUpdate(i);
            }
        }
        return ItemStack.EMPTY;
    }

    /** Removes and returns one egg from a random filled slot (extras §3.1: what a fox grabs), or {@link ItemStack#EMPTY}. */
    public ItemStack takeRandomEgg(RandomSource random) {
        int filled = eggCount();
        if (filled == 0) {
            return ItemStack.EMPTY;
        }
        int pick = random.nextInt(filled);
        for (int i = 0; i < SLOTS; i++) {
            if (!items.get(i).isEmpty() && pick-- == 0) {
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
            int fertile = fertileCount();
            if (state.hasProperty(NestBlock.EGGS) && (state.getValue(NestBlock.EGGS) != eggs || state.getValue(NestBlock.FERTILE) != fertile)) {
                level.setBlock(worldPosition, state.setValue(NestBlock.EGGS, eggs).setValue(NestBlock.FERTILE, fertile), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        machine = new BroodingMachine(
                BroodState.values()[Math.clamp(input.getIntOr(BROOD_STATE, 0), 0, BroodState.values().length - 1)],
                input.getIntOr(BROOD_PROGRESS, 0), input.getIntOr(BROOD_ABSENT, 0));
        broodyHen = input.read(BROODY_HEN, UUIDUtil.CODEC).orElse(null);
        long[] saved = input.read(LAID_AT, Codec.LONG_STREAM.xmap(LongStream::toArray, LongStream::of)).orElse(new long[0]);
        for (int i = 0; i < SLOTS; i++) {
            laidAt[i] = i < saved.length ? saved[i] : UNKNOWN;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt(BROOD_STATE, machine.state().ordinal());
        output.putInt(BROOD_PROGRESS, machine.progress());
        output.putInt(BROOD_ABSENT, machine.absentTicks());
        output.storeNullable(BROODY_HEN, UUIDUtil.CODEC, broodyHen);
        output.store(LAID_AT, Codec.LONG_STREAM.xmap(LongStream::toArray, LongStream::of), laidAt);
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
        laidAt[slot] = UNKNOWN;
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
        return side == Direction.DOWN && NestHopperRule.canExtract(machine.state(), isFertile(stack));
    }
}
