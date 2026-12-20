package dev.peckandperch.registry;

import dev.peckandperch.Constants;
import dev.peckandperch.coop.ChickenWireBlock;
import dev.peckandperch.coop.CoopBoardBlock;
import dev.peckandperch.coop.CoopDoorBlock;
import dev.peckandperch.coop.FeederBlock;
import dev.peckandperch.coop.IncubatorBlock;
import dev.peckandperch.coop.IncubatorRules;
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

    /** Extras §4.1: copper and glass; light level 3 while warm. */
    public static final Supplier<Block> INCUBATOR = Services.PLATFORM.register(BuiltInRegistries.BLOCK, "incubator",
            () -> new IncubatorBlock(BlockBehaviour.Properties.of()
                    .setId(Constants.key(Registries.BLOCK, "incubator"))
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.COPPER)
                    .lightLevel(state -> state.getValue(IncubatorBlock.LIT) ? IncubatorRules.LIGHT : 0)
                    .noOcclusion()));

    public static final Supplier<Block> FEEDER = Services.PLATFORM.register(BuiltInRegistries.BLOCK, "feeder",
            () -> new FeederBlock(BlockBehaviour.Properties.of()
                    .setId(Constants.key(Registries.BLOCK, "feeder"))
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F)
                    .sound(BlockSoundSets.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));

    public static final Supplier<Block> CHICKEN_WIRE = Services.PLATFORM.register(BuiltInRegistries.BLOCK, "chicken_wire",
            () -> new ChickenWireBlock(BlockBehaviour.Properties.of()
                    .setId(Constants.key(Registries.BLOCK, "chicken_wire"))
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.METAL)
                    .noOcclusion()));

    public static final Supplier<Block> COOP_BOARD = Services.PLATFORM.register(BuiltInRegistries.BLOCK, "coop_board",
            () -> new CoopBoardBlock(BlockBehaviour.Properties.of()
                    .setId(Constants.key(Registries.BLOCK, "coop_board"))
                    .mapColor(MapColor.WOOD)
                    .strength(1.0F)
                    .sound(BlockSoundSets.WOOD)
                    .ignitedByLava()
                    .noCollision()));

    /** Portinhola: lets only the chickens of the tag through; opens at dawn, closes at 13000. */
    public static final Supplier<Block> COOP_DOOR = Services.PLATFORM.register(BuiltInRegistries.BLOCK, "coop_door",
            () -> new CoopDoorBlock(BlockBehaviour.Properties.of()
                    .setId(Constants.key(Registries.BLOCK, "coop_door"))
                    .mapColor(MapColor.WOOD)
                    .strength(3.0F)
                    .sound(BlockSoundSets.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));

    private ModBlocks() {
    }

    public static void init() {
        Services.PLATFORM.onSetup(() -> ((FireBlockAccessor) Blocks.FIRE).peckandperch$setFlammable(NEST.get(), 60, 20));
        Services.PLATFORM.onSetup(() -> ((FireBlockAccessor) Blocks.FIRE).peckandperch$setFlammable(PERCH.get(), 5, 20));
        Services.PLATFORM.onSetup(() -> ((FireBlockAccessor) Blocks.FIRE).peckandperch$setFlammable(FEEDER.get(), 5, 20));
        Services.PLATFORM.onSetup(() -> ((FireBlockAccessor) Blocks.FIRE).peckandperch$setFlammable(COOP_BOARD.get(), 30, 60));
        Services.PLATFORM.onSetup(() -> ((FireBlockAccessor) Blocks.FIRE).peckandperch$setFlammable(COOP_DOOR.get(), 5, 20));
    }
}
