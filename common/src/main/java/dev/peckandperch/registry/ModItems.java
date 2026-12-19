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

    // vanilla keeps its tab keys private in 26.4.1
    private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));

    private ModItems() {
    }

    public static void init() {
        Services.PLATFORM.addToCreativeTab(FUNCTIONAL_BLOCKS, NEST);
    }
}
