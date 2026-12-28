package org.easyhomo.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.easyhomo.core.ToneSettings;

@Mod("easyhomo")
public final class EasyHomoNeoForge {
    public EasyHomoNeoForge(IEventBus modEventBus) {
        System.out.println("[EasyHomo] core loaded with "
            + ToneSettings.defaults().getPresets().size() + " default tones");
    }
}
