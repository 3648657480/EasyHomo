package org.easyhomo.forgelegacy;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.easyhomo.core.ToneSettings;

@Mod(
    modid = "easyhomo",
    name = "EasyHomo",
    version = "0.1.0",
    clientSideOnly = true,
    acceptableRemoteVersions = "*"
)
public final class EasyHomoForgeLegacy {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        System.out.println("[EasyHomo] core loaded with "
            + ToneSettings.defaults().getPresets().size() + " default tones");
    }
}
