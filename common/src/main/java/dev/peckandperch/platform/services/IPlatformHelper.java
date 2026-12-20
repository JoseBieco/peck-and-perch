package dev.peckandperch.platform.services;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.BiConsumer;
import dev.peckandperch.chicken.ChickenFlag;
import dev.peckandperch.chicken.SyncedChickenFlags;
import net.minecraft.world.entity.animal.chicken.Chicken;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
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

    /** Runs for every entity that joins a server level (spawned, loaded from disk or changing dimension). */
    void onServerEntityJoin(Consumer<Entity> listener);

    void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item);

    /** Places {@code item} right after the vanilla {@code after} in the tab, beside similar items. */
    void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<? extends ItemLike> item, ItemLike after);

    /** Spec §2: per-chicken data the client must see; Fabric/Forge use mixin synched data, NeoForge attachments. */
    /** Registers a server → client payload; {@code clientHandler} runs on the client thread. */
    <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec, Consumer<T> clientHandler);

    /** Registers a client → server payload; {@code handler} runs on the server thread. */
    <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** Client side only. */
    void sendToServer(CustomPacketPayload payload);

    default boolean getChickenFlag(Chicken chicken, ChickenFlag flag) {
        return ((SyncedChickenFlags) chicken).peckandperch$getFlag(flag);
    }

    default void setChickenFlag(Chicken chicken, ChickenFlag flag, boolean value) {
        ((SyncedChickenFlags) chicken).peckandperch$setFlag(flag, value);
    }
}
