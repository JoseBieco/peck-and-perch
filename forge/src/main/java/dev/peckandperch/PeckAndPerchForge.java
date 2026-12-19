package dev.peckandperch;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public final class PeckAndPerchForge {

    public PeckAndPerchForge(FMLJavaModLoadingContext context) {
        PeckAndPerch.init();
    }
}
