package dev.peckandperch.registry;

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

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
