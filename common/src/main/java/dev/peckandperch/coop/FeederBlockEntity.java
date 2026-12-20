package dev.peckandperch.coop;

import dev.peckandperch.chicken.RoosterChicken;
import dev.peckandperch.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/**
 * Extras §4.2: one slot of chicken food. Feeds chicks nearby, and by day keeps the flock's
 * wandering within 8 blocks of it. It never makes adults breed.
 */
public class FeederBlockEntity extends BlockEntity implements WorldlyContainer {

    private static final int TICK_INTERVAL = 20;
    private static final int[] TOP = {0};
    private static final int[] NONE = {};
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    public FeederBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FEEDER.get(), pos, state);
    }

    public static boolean isFeed(ItemStack stack) {
        return stack.is(ItemTags.CHICKEN_FOOD);
    }

    public int seeds() {
        return items.getFirst().getCount();
    }

    /** Puts in as much of {@code stack} as fits (the whole stack, like the composter takes one); returns how many went in. */
    public int fill(ItemStack stack, boolean keepStack) {
        ItemStack inside = items.getFirst();
        if (!isFeed(stack) || !inside.isEmpty() && !ItemStack.isSameItemSameComponents(inside, stack)) {
            return 0;
        }
        int moved = Math.min(stack.getCount(), FeederRules.CAPACITY - inside.getCount());
        if (moved <= 0) {
            return 0;
        }
        if (inside.isEmpty()) {
            items.set(0, stack.copyWithCount(moved));
        } else {
            inside.grow(moved);
        }
        if (!keepStack) {
            stack.shrink(moved);
        }
        setChanged();
        return moved;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FeederBlockEntity feeder) {
        long time = level.getGameTime() + pos.asLong();
        if (time % TICK_INTERVAL != 0 || !(level instanceof ServerLevel server)) {
            return;
        }
        if (time % FeederRules.CHICK_MEAL_INTERVAL == 0) {
            feeder.feedChicks(server);
        }
        if (time % FeederRules.HOME_INTERVAL == 0) {
            feeder.guideFlock(server);
        }
    }

    /** Each chick within 8 blocks eats one seed and grows as much as a hand-fed one does (10% of what is left). */
    public void feedChicks(ServerLevel level) {
        for (Chicken chick : level.getEntitiesOfClass(Chicken.class, new AABB(worldPosition).inflate(FeederRules.CHICK_RADIUS), Chicken::isBaby)) {
            ItemStack seeds = items.getFirst();
            if (seeds.isEmpty()) {
                break;
            }
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, seeds.getItem()),
                    chick.getX(), chick.getY() + 0.3, chick.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
            chick.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-chick.getAge()), true);
            seeds.shrink(1);
        }
        setChanged();
    }

    /** By day chickens nearby wander around the feeder; at night they are let go so they can reach their perch. */
    private void guideFlock(ServerLevel level) {
        boolean day = level.isBrightOutside() && seeds() > 0;
        for (Chicken chicken : level.getEntitiesOfClass(Chicken.class, new AABB(worldPosition).inflate(FeederRules.HOME_SEARCH_RADIUS))) {
            boolean ours = chicken.hasHome() && chicken.getHomePosition().equals(worldPosition);
            if (day && !chicken.hasHome() && !((RoosterChicken) chicken).peckandperch$isBroody()) {
                chicken.setHomeTo(worldPosition, FeederRules.HOME_RADIUS);
            } else if (!day && ours) {
                chicken.clearHome();
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) {
            for (Chicken chicken : server.getEntitiesOfClass(Chicken.class, new AABB(pos).inflate(FeederRules.HOME_SEARCH_RADIUS * 2),
                    c -> c.hasHome() && c.getHomePosition().equals(pos))) {
                chicken.clearHome();
            }
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            int fill = FeederRules.fillLevel(seeds());
            if (state.hasProperty(FeederBlock.FILL) && state.getValue(FeederBlock.FILL) != fill) {
                level.setBlock(worldPosition, state.setValue(FeederBlock.FILL, fill), Block.UPDATE_ALL);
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

    // --- Container: a hopper can fill it from above, nothing takes from it ---

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize() {
        return FeederRules.CAPACITY;
    }

    @Override
    public boolean isEmpty() {
        return items.getFirst().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack taken = ContainerHelper.removeItem(items, slot, count);
        setChanged();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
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
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? TOP : NONE;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side == Direction.UP && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isFeed(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }
}
