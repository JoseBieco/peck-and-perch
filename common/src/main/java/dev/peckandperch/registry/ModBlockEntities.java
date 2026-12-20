package dev.peckandperch.registry;

import dev.peckandperch.coop.CoopBoardBlockEntity;
import dev.peckandperch.coop.FeederBlockEntity;
import dev.peckandperch.coop.IncubatorBlockEntity;
import dev.peckandperch.nest.NestBlockEntity;
import dev.peckandperch.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;
import java.util.function.Supplier;

public final class ModBlockEntities {

    public static final Supplier<BlockEntityType<NestBlockEntity>> NEST = Services.PLATFORM.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, "nest",
            () -> new BlockEntityType<>(NestBlockEntity::new, Set.of(ModBlocks.NEST.get())));

    public static final Supplier<BlockEntityType<IncubatorBlockEntity>> INCUBATOR = Services.PLATFORM.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, "incubator",
            () -> new BlockEntityType<>(IncubatorBlockEntity::new, Set.of(ModBlocks.INCUBATOR.get())));

    public static final Supplier<BlockEntityType<FeederBlockEntity>> FEEDER = Services.PLATFORM.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, "feeder",
            () -> new BlockEntityType<>(FeederBlockEntity::new, Set.of(ModBlocks.FEEDER.get())));

    public static final Supplier<BlockEntityType<CoopBoardBlockEntity>> COOP_BOARD = Services.PLATFORM.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, "coop_board",
            () -> new BlockEntityType<>(CoopBoardBlockEntity::new, Set.of(ModBlocks.COOP_BOARD.get())));

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
