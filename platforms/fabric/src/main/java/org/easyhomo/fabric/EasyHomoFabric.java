package org.easyhomo.fabric;

import net.fabricmc.api.ClientModInitializer;
import org.easyhomo.core.ToneSettings;

public final class EasyHomoFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("[EasyHomo] core loaded with "
            + ToneSettings.defaults().getPresets().size() + " default tones");
    }
}
