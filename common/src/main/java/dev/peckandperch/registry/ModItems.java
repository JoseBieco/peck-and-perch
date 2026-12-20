package dev.peckandperch.registry;

import dev.peckandperch.Constants;
import dev.peckandperch.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import dev.peckandperch.basket.EggBasketItem;
import dev.peckandperch.nest.RottenEggItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public final class ModItems {

    public static final Supplier<Item> NEST = Services.PLATFORM.register(BuiltInRegistries.ITEM, "nest",
            () -> new BlockItem(ModBlocks.NEST.get(), new Item.Properties()
                    .setId(Constants.key(Registries.ITEM, "nest"))
                    .useBlockDescriptionPrefix()));

    public static final Supplier<Item> PERCH = Services.PLATFORM.register(BuiltInRegistries.ITEM, "perch",
            () -> new BlockItem(ModBlocks.PERCH.get(), new Item.Properties()
                    .setId(Constants.key(Registries.ITEM, "perch"))
                    .useBlockDescriptionPrefix()));

    /** Spec §3: fishing bait (off hand) and chick feed (#minecraft:chicken_food). */
    public static final Supplier<Item> WORM = Services.PLATFORM.register(BuiltInRegistries.ITEM, "worm",
            () -> new Item(new Item.Properties().setId(Constants.key(Registries.ITEM, "worm"))));

    /** Extras §3.3: an infertile egg left in a nest too long; thrown, it leaves a nausea cloud. */
    public static final Supplier<Item> ROTTEN_EGG = Services.PLATFORM.register(BuiltInRegistries.ITEM, "rotten_egg",
            () -> new RottenEggItem(new Item.Properties().setId(Constants.key(Registries.ITEM, "rotten_egg")).stacksTo(16)));

    /** Extras §3.4: holds 64 eggs and collects nests by the hopper's rule. */
    public static final Supplier<Item> EGG_BASKET = Services.PLATFORM.register(BuiltInRegistries.ITEM, "egg_basket",
            () -> new EggBasketItem(new Item.Properties().setId(Constants.key(Registries.ITEM, "egg_basket")).stacksTo(1)));

    public static final Supplier<Item> INCUBATOR = Services.PLATFORM.register(BuiltInRegistries.ITEM, "incubator",
            () -> new BlockItem(ModBlocks.INCUBATOR.get(), new Item.Properties()
                    .setId(Constants.key(Registries.ITEM, "incubator"))
                    .useBlockDescriptionPrefix()));

    public static final Supplier<Item> FEEDER = Services.PLATFORM.register(BuiltInRegistries.ITEM, "feeder",
            () -> new BlockItem(ModBlocks.FEEDER.get(), new Item.Properties()
                    .setId(Constants.key(Registries.ITEM, "feeder"))
                    .useBlockDescriptionPrefix()));

    public static final Supplier<Item> CHICKEN_WIRE = Services.PLATFORM.register(BuiltInRegistries.ITEM, "chicken_wire",
            () -> new BlockItem(ModBlocks.CHICKEN_WIRE.get(), new Item.Properties()
                    .setId(Constants.key(Registries.ITEM, "chicken_wire"))
                    .useBlockDescriptionPrefix()));

    public static final Supplier<Item> COOP_BOARD = Services.PLATFORM.register(BuiltInRegistries.ITEM, "coop_board",
            () -> new BlockItem(ModBlocks.COOP_BOARD.get(), new Item.Properties()
                    .setId(Constants.key(Registries.ITEM, "coop_board"))
                    .useBlockDescriptionPrefix()));

    public static final Supplier<Item> COOP_DOOR = Services.PLATFORM.register(BuiltInRegistries.ITEM, "coop_door",
            () -> new BlockItem(ModBlocks.COOP_DOOR.get(), new Item.Properties()
                    .setId(Constants.key(Registries.ITEM, "coop_door"))
                    .useBlockDescriptionPrefix()));

    // vanilla keeps its tab keys private in 26.4.1
    private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));
    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("building_blocks"));
    private static final ResourceKey<CreativeModeTab> INGREDIENTS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("ingredients"));

    private static final ResourceKey<CreativeModeTab> COMBAT =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("combat"));

    private static final ResourceKey<CreativeModeTab> TOOLS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));

    private static final ResourceKey<CreativeModeTab> REDSTONE_BLOCKS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("redstone_blocks"));

    private ModItems() {
    }

    public static void init() {
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, NEST);
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, PERCH);
        Services.PLATFORM.addToCreativeTab(INGREDIENTS, WORM);
        Services.PLATFORM.addToCreativeTab(COMBAT, ROTTEN_EGG, Items.EGG);
        Services.PLATFORM.addToCreativeTab(TOOLS, EGG_BASKET, Items.BUNDLE);
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, INCUBATOR);
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, FEEDER);
        // iron bars live in Building Blocks only, so the wire goes in both: the spec's tab and next to the bars
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, CHICKEN_WIRE);
        Services.PLATFORM.addToCreativeTab(BUILDING_BLOCKS, CHICKEN_WIRE, Items.IRON_BARS);
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, COOP_BOARD, Items.LECTERN);
        Services.PLATFORM.addToCreativeTab(REDSTONE_BLOCKS, COOP_DOOR, Items.OAK_TRAPDOOR);
    }
}
