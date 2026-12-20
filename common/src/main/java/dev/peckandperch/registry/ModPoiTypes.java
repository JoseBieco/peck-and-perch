package dev.peckandperch.registry;

import dev.peckandperch.perch.PerchSeats;

import dev.peckandperch.Constants;
import dev.peckandperch.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public final class ModPoiTypes {

    public static final ResourceKey<PoiType> NEST = Constants.key(Registries.POINT_OF_INTEREST_TYPE, "nest");

    public static final ResourceKey<PoiType> PERCH = Constants.key(Registries.POINT_OF_INTEREST_TYPE, "perch");

    public static final ResourceKey<PoiType> INCUBATOR = Constants.key(Registries.POINT_OF_INTEREST_TYPE, "incubator");

    public static final ResourceKey<PoiType> FEEDER = Constants.key(Registries.POINT_OF_INTEREST_TYPE, "feeder");

    /** Portinhola §6: only so the coop notebook can find the doors. */
    public static final ResourceKey<PoiType> COOP_DOOR = Constants.key(Registries.POINT_OF_INTEREST_TYPE, "coop_door");

    private ModPoiTypes() {
    }

    public static void init() {
        Services.PLATFORM.registerPoi("nest", 1, 1, ModBlocks.NEST);
        Services.PLATFORM.registerPoi("perch", PerchSeats.COUNT, 1, ModBlocks.PERCH);
        Services.PLATFORM.registerPoi("incubator", 0, 1, ModBlocks.INCUBATOR);
        Services.PLATFORM.registerPoi("feeder", 0, 1, ModBlocks.FEEDER);
        Services.PLATFORM.registerPoi("coop_door", 0, 1, ModBlocks.COOP_DOOR);
    }
}
