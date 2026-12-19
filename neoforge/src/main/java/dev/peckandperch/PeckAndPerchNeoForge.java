package dev.peckandperch;

import dev.peckandperch.platform.NeoForgePlatformHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class PeckAndPerchNeoForge {

    public PeckAndPerchNeoForge(IEventBus modBus) {
        NeoForgePlatformHelper.modBus = modBus;
        NeoForgeAttachments.TYPES.register(modBus);
        PeckAndPerch.init();
    }
}
