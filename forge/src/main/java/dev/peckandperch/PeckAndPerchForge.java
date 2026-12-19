package dev.peckandperch;

import dev.peckandperch.platform.ForgePlatformHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public final class PeckAndPerchForge {

    public PeckAndPerchForge(FMLJavaModLoadingContext context) {
        ForgePlatformHelper.modBusGroup = context.getModBusGroup();
        PeckAndPerch.init();
    }
}
