package dev.peckandperch.platform;

import dev.peckandperch.Constants;
import dev.peckandperch.platform.services.IPlatformHelper;
import com.google.common.collect.ImmutableSet;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import java.util.function.Supplier;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        T value = Registry.register(registry, Constants.id(name), factory.get());
        return () -> value;
    }

    @Override
    public void registerPoi(String name, int maxTickets, int validRange, Supplier<? extends Block> block) {
        // made accessible by fabric-transitive-access-wideners; also maps the block states to the type
        PoiTypes.register(Constants.key(Registries.POINT_OF_INTEREST_TYPE, name),
                ImmutableSet.copyOf(block.get().getStateDefinition().getPossibleStates()), maxTickets, validRange);
    }

    @Override
    public void onSetup(Runnable task) {
        task.run(); // Fabric registers immediately, so everything already exists
    }

    @Override
    public void onServerEntityJoin(Consumer<Entity> listener) {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> listener.accept(entity));
    }

    @Override
    public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item) {
        CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.accept(item.get()));
    }

    @Override
    public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item, ItemLike after) {
        CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.insertAfter(after, item.get()));
    }
}
