package org.easyhomo.forge;

import net.minecraftforge.fml.common.Mod;
import org.easyhomo.core.ToneSettings;

@Mod(EasyHomoForge.MOD_ID)
public final class EasyHomoForge {
    public static final String MOD_ID = "easyhomo";

    public EasyHomoForge() {
        System.out.println("[EasyHomo] core loaded with "
            + ToneSettings.defaults().getPresets().size() + " default tones");
    }
}
