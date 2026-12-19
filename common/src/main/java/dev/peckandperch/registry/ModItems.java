package dev.peckandperch.registry;

import dev.peckandperch.Constants;
import dev.peckandperch.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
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

    // vanilla keeps its tab keys private in 26.4.1
    private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));
    private static final ResourceKey<CreativeModeTab> INGREDIENTS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("ingredients"));

    private ModItems() {
    }

    public static void init() {
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, NEST);
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, PERCH);
        Services.PLATFORM.addToCreativeTab(INGREDIENTS, WORM);
    }
}
