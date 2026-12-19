package dev.peckandperch;

import net.fabricmc.api.ModInitializer;

public class PeckAndPerchFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        PeckAndPerch.init();
    }
}
