package dev.peckandperch.platform;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.function.BiConsumer;
import dev.peckandperch.Constants;
import dev.peckandperch.NeoForgeAttachments;
import dev.peckandperch.chicken.ChickenFlag;
import net.minecraft.world.entity.animal.chicken.Chicken;
import dev.peckandperch.platform.services.IPlatformHelper;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import java.util.function.Supplier;

public class NeoForgePlatformHelper implements IPlatformHelper {

    /** Set by the mod constructor before common init runs. */
    public static IEventBus modBus;
    private static final Map<ResourceKey<?>, DeferredRegister<?>> REGISTERS = new HashMap<>();

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        DeferredRegister<Object> deferred = (DeferredRegister<Object>) REGISTERS.computeIfAbsent(registry.key(), key -> {
            DeferredRegister<?> created = DeferredRegister.create((ResourceKey) key, Constants.MOD_ID);
            created.register(modBus);
            return created;
        });
        return (Supplier<T>) deferred.register(name, factory);
    }

    @Override
    public boolean getChickenFlag(Chicken chicken, ChickenFlag flag) {
        return chicken.getData(NeoForgeAttachments.of(flag));
    }

    @Override
    public void setChickenFlag(Chicken chicken, ChickenFlag flag, boolean value) {
        chicken.setData(NeoForgeAttachments.of(flag), value);
        if (!chicken.level().isClientSide()) {
            chicken.syncData(NeoForgeAttachments.of(flag));
        }
    }

    @Override
    public void onSetup(Runnable task) {
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(task));
    }

    @Override
    public void onServerEntityJoin(Consumer<Entity> listener) {
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {
            if (!event.getLevel().isClientSide()) {
                listener.accept(event.getEntity());
            }
        });
    }

    @Override
    public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item) {
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == tab) {
                event.accept(item.get());
            }
        });
    }

    @Override
    public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item, ItemLike after) {
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == tab) {
                event.insertAfter(new ItemStack(after), new ItemStack(item.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        });
    }

    private static final String NETWORK_VERSION = "1";

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec, Consumer<T> clientHandler) {
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar(NETWORK_VERSION)
                .playToClient(type, codec, (payload, context) -> clientHandler.accept(payload)));
    }

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar(NETWORK_VERSION)
                .playToServer(type, codec, (payload, context) -> handler.accept(payload, (ServerPlayer) context.player())));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }
}
