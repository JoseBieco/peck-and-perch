package dev.peckandperch.platform.services;

import com.google.common.collect.ImmutableSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

/** The single abstraction point between loaders. */
public interface IPlatformHelper {

    String getPlatformName();

    /** Registers {@code factory} as {@code peckandperch:<name>}; the supplier is valid once the loader has run registration. */
    <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory);

    /** Registers a point of interest type matching every state of {@code block}. */
    default void registerPoi(String name, int maxTickets, int validRange, Supplier<? extends Block> block) {
        // NeoForge and Forge map the block states of registered POI types themselves
        register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, name,
                () -> new PoiType(ImmutableSet.copyOf(block.get().getStateDefinition().getPossibleStates()), maxTickets, validRange));
    }

    /** Runs {@code task} once registration is finished (common setup), on the main thread. */
    void onSetup(Runnable task);

    void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item);
}
