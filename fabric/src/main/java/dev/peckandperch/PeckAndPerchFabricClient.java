package dev.peckandperch;

import dev.peckandperch.platform.FabricPlatformHelper;
import net.fabricmc.api.ClientModInitializer;

public class PeckAndPerchFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricPlatformHelper.CLIENT_RECEIVERS.forEach(Runnable::run);
    }
}
