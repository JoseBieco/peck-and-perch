package dev.peckandperch.basket;

import com.mojang.serialization.Codec;
import dev.peckandperch.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Extras §3.4: what an egg basket holds, newest kind first (as the bundle keeps it). The bundle's
 * own component caps every item at one stack's worth (16 eggs), so the basket keeps its own.
 */
public record EggBasketContents(List<ItemStackTemplate> items) {

    public static final int CAPACITY = 64;
    public static final TagKey<Item> EGGS = TagKey.create(Registries.ITEM, Constants.id("eggs"));
    public static final EggBasketContents EMPTY = new EggBasketContents(List.of());
    public static final Codec<EggBasketContents> CODEC = ItemStackTemplate.CODEC.listOf().xmap(EggBasketContents::new, EggBasketContents::items);
    public static final StreamCodec<RegistryFriendlyByteBuf, EggBasketContents> STREAM_CODEC =
            ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list()).map(EggBasketContents::new, EggBasketContents::items);

    public int total() {
        return items.stream().mapToInt(ItemStackTemplate::count).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Takes as many of {@code eggs} as fit (shrinking it) and returns the new contents. */
    public EggBasketContents insert(ItemStack eggs) {
        int accepted = eggs.is(EGGS) ? Math.min(eggs.getCount(), CAPACITY - total()) : 0;
        if (accepted <= 0) {
            return this;
        }
        List<ItemStackTemplate> next = new ArrayList<>(items);
        int same = -1;
        for (int i = 0; i < next.size(); i++) {
            if (ItemStack.isSameItemSameComponents(one(next.get(i)), eggs)) {
                same = i;
                break;
            }
        }
        int count = accepted + (same >= 0 ? next.remove(same).count() : 0);
        next.addFirst(ItemStackTemplate.fromNonEmptyStack(eggs, count));
        eggs.shrink(accepted);
        return new EggBasketContents(List.copyOf(next));
    }

    /** The newest kind, up to one stack of it, or {@link ItemStack#EMPTY}. */
    public ItemStack peekNewest() {
        if (items.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStackTemplate newest = items.getFirst();
        return one(newest).copyWithCount(Math.min(newest.count(), one(newest).getMaxStackSize()));
    }

    /** Every egg as real stacks no bigger than an egg stack (a template holds up to 64). */
    public List<ItemStack> stacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemStackTemplate entry : items) {
            ItemStack one = one(entry);
            for (int left = entry.count(); left > 0; left -= one.getMaxStackSize()) {
                stacks.add(one.copyWithCount(Math.min(left, one.getMaxStackSize())));
            }
        }
        return stacks;
    }

    // an entry may hold more than a stack, which ItemStackTemplate#create refuses
    private static ItemStack one(ItemStackTemplate entry) {
        return entry.withCount(1).create();
    }

    /** Contents without {@code count} of the newest kind. */
    public EggBasketContents withoutNewest(int count) {
        List<ItemStackTemplate> next = new ArrayList<>(items);
        ItemStackTemplate newest = next.removeFirst();
        if (newest.count() > count) {
            next.addFirst(newest.withCount(newest.count() - count));
        }
        return new EggBasketContents(List.copyOf(next));
    }
}
