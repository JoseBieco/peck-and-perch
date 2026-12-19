package dev.peckandperch.registry;

import dev.peckandperch.Constants;
import dev.peckandperch.mixin.FireBlockAccessor;
import dev.peckandperch.nest.NestBlock;
import dev.peckandperch.perch.PerchBlock;
import dev.peckandperch.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

public final class ModBlocks {

    public static final Supplier<Block> NEST = Services.PLATFORM.register(BuiltInRegistries.BLOCK, "nest",
            () -> new NestBlock(BlockBehaviour.Properties.of()
                    .setId(Constants.key(Registries.BLOCK, "nest"))
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.5F)
                    .sound(BlockSoundSets.GRASS)
                    .ignitedByLava()
                    .noOcclusion()));

    public static final Supplier<Block> PERCH = Services.PLATFORM.register(BuiltInRegistries.BLOCK, "perch",
            () -> new PerchBlock(BlockBehaviour.Properties.of()
                    .setId(Constants.key(Registries.BLOCK, "perch"))
                    .mapColor(MapColor.WOOD)
                    .strength(1.0F)
                    .sound(BlockSoundSets.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));

    private ModBlocks() {
    }

    public static void init() {
        Services.PLATFORM.onSetup(() -> ((FireBlockAccessor) Blocks.FIRE).peckandperch$setFlammable(NEST.get(), 60, 20));
        Services.PLATFORM.onSetup(() -> ((FireBlockAccessor) Blocks.FIRE).peckandperch$setFlammable(PERCH.get(), 5, 20));
    }
}
