package dev.peckandperch;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class PeckAndPerchNeoForge {

    public PeckAndPerchNeoForge(IEventBus modBus) {
        PeckAndPerch.init();
    }
}
