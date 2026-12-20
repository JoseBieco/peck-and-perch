package dev.peckandperch.gametest;

import dev.peckandperch.basket.EggBasketContents;
import dev.peckandperch.basket.EggBasketItem;
import dev.peckandperch.nest.BroodState;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.registry.ModComponents;
import dev.peckandperch.registry.ModItems;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Extras §3.4: capacity, kinds kept apart, saving, and collecting a nest by the hopper's rule. */
final class BasketGameTests {

    private BasketGameTests() {
    }

    static void register() {
        ModGameTests.test("basket_holds_64_eggs", helper -> {
            EggBasketContents contents = EggBasketContents.EMPTY;
            for (int i = 0; i < 4; i++) {
                contents = contents.insert(new ItemStack(Items.EGG, 16));
            }
            ItemStack extra = new ItemStack(Items.BROWN_EGG, 6);
            contents = contents.insert(extra);
            helper.assertValueEqual(contents.total(), 64, "eggs in a full basket");
            helper.assertValueEqual(extra.getCount(), 6, "eggs left over");
            helper.assertValueEqual(contents.items().size(), 1, "one entry for 64 plain eggs");

            ItemStack fertile = new ItemStack(Items.EGG);
            fertile.set(ModComponents.FERTILE.get(), Unit.INSTANCE);
            EggBasketContents mixed = EggBasketContents.EMPTY.insert(new ItemStack(Items.EGG, 3)).insert(fertile)
                    .insert(new ItemStack(ModItems.ROTTEN_EGG.get(), 2)).insert(new ItemStack(Items.WHEAT, 5));
            helper.assertValueEqual(mixed.items().size(), 3, "plain, fertile and rotten kept apart; wheat refused");
            helper.assertTrue(mixed.peekNewest().is(ModItems.ROTTEN_EGG.get()), "newest kind comes out first");
            helper.assertValueEqual(contents.stacks().size(), 4, "64 eggs come out as four stacks of 16");

            var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
            EggBasketContents loaded = EggBasketContents.CODEC.parse(ops, EggBasketContents.CODEC.encodeStart(ops, mixed).getOrThrow()).getOrThrow();
            helper.assertValueEqual(loaded, mixed, "contents after saving and loading");
            helper.succeed();
        });

        ModGameTests.test("basket_collects_nest_except_brooding_fertile", helper -> {
            NestBlockEntity nest = BroodingGameTests.nest(helper, 3, 1);
            BroodingGameTests.sittingHen(helper, nest);
            BroodingGameTests.tick(helper, nest, 1);
            helper.assertValueEqual(nest.broodState(), BroodState.BROODY, "nest state");
            ItemStack basket = new ItemStack(ModItems.EGG_BASKET.get());
            helper.assertValueEqual(EggBasketItem.collect(basket, nest), 1, "eggs collected");
            helper.assertValueEqual(nest.fertileCount(), 3, "fertile eggs left under the hen");
            helper.assertValueEqual(EggBasketItem.contents(basket).total(), 1, "eggs in the basket");
            helper.succeed();
        });
    }
}
