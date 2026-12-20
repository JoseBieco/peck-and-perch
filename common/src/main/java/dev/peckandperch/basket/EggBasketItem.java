package dev.peckandperch.basket;

import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.ARGB;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Extras §3.4: holds 64 eggs and collects a nest by the hopper's rule, so it never empties a
 * brood. Inventory clicks, sounds, bar and tooltip copy the vanilla bundle.
 */
public class EggBasketItem extends Item {

    private static final int FULL_BAR_COLOR = ARGB.colorFromFloat(1.0F, 1.0F, 0.33F, 0.33F);
    private static final int BAR_COLOR = ARGB.colorFromFloat(1.0F, 0.44F, 0.53F, 1.0F);
    /** Display copies weigh 1/64 each in the bundle tooltip, so its bar reads eggs out of 64. */
    private static final DataComponentPatch DISPLAY_WEIGHT = DataComponentPatch.builder().set(DataComponents.MAX_STACK_SIZE, EggBasketContents.CAPACITY).build();

    public EggBasketItem(Item.Properties properties) {
        super(properties);
    }

    public static EggBasketContents contents(ItemStack basket) {
        return basket.getOrDefault(ModComponents.EGG_BASKET_CONTENTS.get(), EggBasketContents.EMPTY);
    }

    /** The component is absent when empty: the item model picks the empty texture by that. */
    public static void setContents(ItemStack basket, EggBasketContents contents) {
        if (contents.isEmpty()) {
            basket.remove(ModComponents.EGG_BASKET_CONTENTS.get());
        } else {
            basket.set(ModComponents.EGG_BASKET_CONTENTS.get(), contents);
        }
    }

    /** Moves every egg the nest lets a hopper take, until the basket is full; returns how many. */
    public static int collect(ItemStack basket, NestBlockEntity nest) {
        EggBasketContents contents = contents(basket);
        int taken = 0;
        for (int i = 0; i < NestBlockEntity.SLOTS && contents.total() < EggBasketContents.CAPACITY; i++) {
            ItemStack egg = nest.getItem(i);
            if (!egg.isEmpty() && nest.canTakeItemThroughFace(i, egg, Direction.DOWN)) {
                contents = contents.insert(nest.removeItemNoUpdate(i));
                taken++;
            }
        }
        setContents(basket, contents);
        return taken;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof NestBlockEntity nest)) {
            return InteractionResult.PASS;
        }
        if (!context.getLevel().isClientSide() && collect(context.getItemInHand(), nest) > 0 && context.getPlayer() != null) {
            playInsertSound(context.getPlayer());
        }
        return InteractionResult.SUCCESS;
    }

    /** Right-click in the air throws out the newest egg, as the bundle drops its contents. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack basket = player.getItemInHand(hand);
        EggBasketContents contents = contents(basket);
        if (contents.isEmpty()) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            player.drop(contents.peekNewest().copyWithCount(1), true, Prediction.SERVER_ONLY);
            setContents(basket, contents.withoutNewest(1));
            playRemoveOneSound(player);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
        ItemStack other = slot.getItem();
        EggBasketContents contents = contents(self);
        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            int room = other.is(EggBasketContents.EGGS) ? EggBasketContents.CAPACITY - contents.total() : 0;
            EggBasketContents next = room > 0 ? contents.insert(slot.safeTake(other.getCount(), room, player)) : contents;
            if (next != contents) {
                playInsertSound(player);
            } else {
                playInsertFailSound(player);
            }
            setContents(self, next);
            broadcastChanges(player);
            return true;
        }
        if (clickAction == ClickAction.SECONDARY && other.isEmpty() && !contents.isEmpty()) {
            ItemStack newest = contents.peekNewest();
            ItemStack remainder = slot.safeInsert(newest.copy());
            int moved = newest.getCount() - remainder.getCount();
            if (moved > 0) {
                setContents(self, contents.withoutNewest(moved));
                playRemoveOneSound(player);
            }
            broadcastChanges(player);
            return true;
        }
        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem) {
        EggBasketContents contents = contents(self);
        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            EggBasketContents next = slot.allowModification(player) ? contents.insert(other) : contents;
            if (next != contents) {
                playInsertSound(player);
            } else {
                playInsertFailSound(player);
            }
            setContents(self, next);
            broadcastChanges(player);
            return true;
        }
        if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            if (slot.allowModification(player) && !contents.isEmpty()) {
                ItemStack newest = contents.peekNewest();
                setContents(self, contents.withoutNewest(newest.getCount()));
                carriedItem.set(newest);
                playRemoveOneSound(player);
            }
            broadcastChanges(player);
            return true;
        }
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !contents(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(1 + 12 * contents(stack).total() / EggBasketContents.CAPACITY, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return contents(stack).total() >= EggBasketContents.CAPACITY ? FULL_BAR_COLOR : BAR_COLOR;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack basket) {
        return Optional.of(new BundleTooltip(new BundleContents(contents(basket).items().stream()
                .map(egg -> ItemStackTemplate.fromNonEmptyStack(egg.apply(DISPLAY_WEIGHT)))
                .toList())));
    }

    @Override
    public void onDestroyed(ItemEntity entity) {
        EggBasketContents contents = contents(entity.getItem());
        if (!contents.isEmpty()) {
            setContents(entity.getItem(), EggBasketContents.EMPTY);
            ItemUtils.onContainerDestroyed(entity, contents.stacks().stream());
        }
    }

    private static void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playInsertFailSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL);
    }

    private static void broadcastChanges(Player player) {
        if (player.containerMenu != null) {
            player.containerMenu.slotsChanged(player.getInventory());
        }
    }
}
