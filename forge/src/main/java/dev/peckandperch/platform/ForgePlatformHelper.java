package dev.peckandperch.platform;

import dev.peckandperch.Constants;
import dev.peckandperch.platform.services.IPlatformHelper;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import java.util.function.Supplier;

public class ForgePlatformHelper implements IPlatformHelper {

    /** Set by the mod constructor before common init runs. */
    public static BusGroup modBusGroup;
    private static final Map<ResourceKey<?>, DeferredRegister<?>> REGISTERS = new HashMap<>();

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        DeferredRegister<Object> deferred = (DeferredRegister<Object>) REGISTERS.computeIfAbsent(registry.key(), key -> {
            DeferredRegister<?> created = DeferredRegister.create((ResourceKey) key, Constants.MOD_ID);
            created.register(modBusGroup);
            return created;
        });
        return (Supplier<T>) deferred.register(name, factory);
    }

    @Override
    public void onSetup(Runnable task) {
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(event -> event.enqueueWork(task));
    }

    @Override
    public void onServerEntityJoin(Consumer<Entity> listener) {
        EntityJoinLevelEvent.BUS.addListener(Priority.NORMAL, event -> {
            if (!event.getLevel().isClientSide()) {
                listener.accept(event.getEntity());
            }
        });
    }

    @Override
    public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item) {
        BuildCreativeModeTabContentsEvent.BUS.addListener(event -> {
            if (event.getTabKey() == tab) {
                event.accept(item.get());
            }
        });
    }

    @Override
    public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item, ItemLike after) {
        BuildCreativeModeTabContentsEvent.BUS.addListener(event -> {
            if (event.getTabKey() == tab) {
                event.getEntries().putAfter(new ItemStack(after), new ItemStack(item.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        });
    }
}
