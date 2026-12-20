package dev.peckandperch;

import dev.peckandperch.client.CoopNotebookScreen;
import dev.peckandperch.coop.CoopNotebookPayload;
import dev.peckandperch.coop.CoopRefreshPayload;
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
        Services.PLATFORM.registerClientbound(CoopNotebookPayload.TYPE, CoopNotebookPayload.STREAM_CODEC,
                // a lambda, not a method reference: the screen class must not load on a dedicated server
                payload -> CoopNotebookScreen.receive(payload));
        Services.PLATFORM.registerServerbound(CoopRefreshPayload.TYPE, CoopRefreshPayload.STREAM_CODEC, CoopRefreshPayload::handle);
        ModGameTests.init();
        Constants.LOG.info("Peck & Perch loaded on {}", Services.PLATFORM.getPlatformName());
    }
}
