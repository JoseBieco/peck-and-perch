package dev.peckandperch.platform;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import java.util.function.BiConsumer;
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

    private static final int NETWORK_VERSION = 1;
    private static final Map<CustomPacketPayload.Type<?>, Channel<CustomPacketPayload>> CHANNELS = new HashMap<>();

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec, Consumer<T> clientHandler) {
        CHANNELS.put(type, ChannelBuilder.named(type.id()).networkProtocolVersion(NETWORK_VERSION).payloadChannel()
                .play().clientbound().addMain(type, codec, (payload, context) -> {
                    // Forge runs handlers on the network thread; the common code expects the main thread
                    context.enqueueWork(() -> clientHandler.accept(payload));
                    context.setPacketHandled(true);
                }).build());
    }

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
        CHANNELS.put(type, ChannelBuilder.named(type.id()).networkProtocolVersion(NETWORK_VERSION).payloadChannel()
                .play().serverbound().addMain(type, codec, (payload, context) -> {
                    context.enqueueWork(() -> handler.accept(payload, context.getSender()));
                    context.setPacketHandled(true);
                }).build());
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        CHANNELS.get(payload.type()).send(payload, PacketDistributor.PLAYER.with(player));
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        CHANNELS.get(payload.type()).send(payload, PacketDistributor.SERVER.noArg());
    }
}
