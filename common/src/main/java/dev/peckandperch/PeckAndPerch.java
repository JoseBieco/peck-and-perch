package dev.peckandperch;

import dev.peckandperch.chicken.RoosterAvoidGoal;
import dev.peckandperch.gametest.ModGameTests;
import dev.peckandperch.platform.Services;
import dev.peckandperch.registry.ModBlockEntities;
import dev.peckandperch.registry.ModBlocks;
import dev.peckandperch.registry.ModComponents;
import dev.peckandperch.registry.ModSounds;
import dev.peckandperch.registry.ModGameRules;
import dev.peckandperch.registry.ModItems;
import dev.peckandperch.registry.ModPoiTypes;

/** Common entry point: every loader entrypoint calls {@link #init()}. */
public final class PeckAndPerch {

    private PeckAndPerch() {
    }

    public static void init() {
        // order matters on Fabric, where registration happens immediately
        ModGameRules.init();
        ModComponents.init();
        ModSounds.init();
        Services.PLATFORM.onServerEntityJoin(RoosterAvoidGoal::onEntityJoin);
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModPoiTypes.init();
        ModGameTests.init();
        Constants.LOG.info("Peck & Perch loaded on {}", Services.PLATFORM.getPlatformName());
    }
}
