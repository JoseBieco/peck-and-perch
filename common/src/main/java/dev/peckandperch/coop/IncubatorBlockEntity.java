package dev.peckandperch.coop;

import dev.peckandperch.Constants;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Optional;

/** Extras §4.1: four fertile eggs, each with its own progress, which only moves while the block below is hot. */
public class IncubatorBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final TagKey<net.minecraft.world.level.block.Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK, Constants.id("heat_sources"));
    private static final int TICK_INTERVAL = 20;
    private static final String PROGRESS = "peckandperch:progress";
    private static final int[] ALL = {0, 1, 2, 3};
    private static final int[] NONE = {};
    private final NonNullList<ItemStack> items = NonNullList.withSize(IncubatorRules.SLOTS, ItemStack.EMPTY);
    private final int[] progress = new int[IncubatorRules.SLOTS];

    public IncubatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INCUBATOR.get(), pos, state);
    }

    /** The block below is in {@code #peckandperch:heat_sources}; campfires only count while lit. */
    public static boolean isHeat(BlockState below) {
        return below.is(HEAT_SOURCES) && (!below.hasProperty(CampfireBlock.LIT) || below.getValue(CampfireBlock.LIT));
    }

    public boolean isHeated() {
        return level != null && isHeat(level.getBlockState(worldPosition.below()));
    }

    public int eggCount() {
        return (int) items.stream().filter(stack -> !stack.isEmpty()).count();
    }

    public int progress(int slot) {
        return progress[slot];
    }

    /** Progress of the egg closest to hatching, 0–100, for the coop notebook. */
    public int percent() {
        int best = 0;
        for (int i = 0; i < IncubatorRules.SLOTS; i++) {
            if (!items.get(i).isEmpty()) {
                best = Math.max(best, progress[i]);
            }
        }
        return best * 100 / IncubatorRules.HATCH_TICKS;
    }

    /** Jumps a slot ahead in time; for GameTests. */
    public void setProgress(int slot, int ticks) {
        progress[slot] = ticks;
        setChanged();
    }

    public boolean addEgg(ItemStack egg) {
        if (!IncubatorRules.accepts(NestBlockEntity.isFertile(egg))) {
            return false;
        }
        for (int i = 0; i < IncubatorRules.SLOTS; i++) {
            if (items.get(i).isEmpty()) {
                setItem(i, egg.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    public ItemStack takeLastEgg() {
        for (int i = IncubatorRules.SLOTS - 1; i >= 0; i--) {
            if (!items.get(i).isEmpty()) {
                return removeItem(i, 1);
            }
        }
        return ItemStack.EMPTY;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IncubatorBlockEntity incubator) {
        if ((level.getGameTime() + pos.asLong()) % TICK_INTERVAL == 0 && level instanceof ServerLevel server) {
            incubator.warm(server, TICK_INTERVAL);
        }
    }

    /** Moves every egg {@code ticks} closer to hatching if there is heat; public so GameTests can run it directly. */
    public void warm(ServerLevel level, int ticks) {
        boolean heated = isHeated();
        if (heated) {
            for (int i = 0; i < IncubatorRules.SLOTS; i++) {
                if (items.get(i).isEmpty()) {
                    continue;
                }
                int stage = IncubatorRules.crackStage(progress[i]);
                progress[i] += ticks;
                if (progress[i] >= IncubatorRules.HATCH_TICKS) {
                    hatch(level, items.get(i));
                    items.set(i, ItemStack.EMPTY);
                    progress[i] = 0;
                } else if (IncubatorRules.crackStage(progress[i]) != stage) {
                    level.playSound(null, worldPosition, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 0.3F, 1.2F);
                }
            }
        }
        setChanged(heated);
    }

    private void hatch(ServerLevel level, ItemStack egg) {
        Chicken chick = EntityTypes.CHICKEN.create(level, EntitySpawnReason.BREEDING);
        if (chick == null) {
            return;
        }
        Vec3 spot = hatchSpot(level);
        chick.setAge(AgeableMob.BABY_START_AGE);
        chick.snapTo(spot.x, spot.y, spot.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        Optional.ofNullable(egg.get(DataComponents.CHICKEN_VARIANT)).ifPresent(chick::setVariant);
        level.addFreshEntity(chick);
    }

    /** On top if there is room, otherwise the first free side. */
    private Vec3 hatchSpot(ServerLevel level) {
        BlockPos above = worldPosition.above();
        if (level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
            return Vec3.atBottomCenterOf(worldPosition).add(0, 10 / 16.0, 0);
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos beside = worldPosition.relative(side);
            if (level.getBlockState(beside).getCollisionShape(level, beside).isEmpty()) {
                return Vec3.atBottomCenterOf(beside);
            }
        }
        return Vec3.atBottomCenterOf(above);
    }

    @Override
    public void setChanged() {
        setChanged(level != null && isHeated());
    }

    private void setChanged(boolean heated) {
        super.setChanged();
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockState state = getBlockState();
        if (!state.hasProperty(IncubatorBlock.LIT)) {
            return;
        }
        BlockState updated = state.setValue(IncubatorBlock.LIT, heated);
        for (int i = 0; i < IncubatorRules.SLOTS; i++) {
            updated = updated.setValue(IncubatorBlock.EGG[i], items.get(i).isEmpty() ? 0 : IncubatorRules.crackStage(progress[i]));
        }
        if (updated != state) {
            level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.clear();
        ContainerHelper.loadAllItems(input, items);
        int[] saved = input.getIntArray(PROGRESS).orElse(new int[0]);
        Arrays.fill(progress, 0);
        System.arraycopy(saved, 0, progress, 0, Math.min(saved.length, progress.length));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putIntArray(PROGRESS, progress);
    }

    // --- Container: hoppers put fertile eggs in from the top and sides; nothing comes out ---

    @Override
    public int getContainerSize() {
        return IncubatorRules.SLOTS;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack taken = ContainerHelper.removeItem(items, slot, count);
        progress[slot] = 0;
        setChanged();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        progress[slot] = 0;
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        progress[slot] = 0;
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }

    @Override
    public void clearContent() {
        items.clear();
        Arrays.fill(progress, 0);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? NONE : ALL;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return items.get(slot).isEmpty() && NestBlockEntity.isNestEgg(stack) && IncubatorRules.accepts(NestBlockEntity.isFertile(stack));
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }
}
