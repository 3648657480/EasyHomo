package org.easyhomo.core;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Stateful, platform-independent facade for hotkeys and the chat send hook.
 * All mutations are persisted before returning; failures keep the new state in
 * memory so the session remains usable even if the config path is read-only.
 */
public final class ToneSession {
    private final Path configFile;
    private final boolean configWritable;
    private ToneSettings settings;

    public ToneSession(Path configFile) {
        this.configFile = Objects.requireNonNull(configFile, "configFile");
        ToneConfigStore.LoadResult loaded = ToneConfigStore.loadResult(configFile);
        this.settings = loaded.getSettings();
        this.configWritable = loaded.isWritable();
    }

    public synchronized ToneSettings getSettings() {
        return settings;
    }

    public synchronized ToneSettings toggleEnabled() {
        settings = settings.withEnabled(!settings.isEnabled());
        persist();
        return settings;
    }

    public synchronized ToneSettings toggleAutoAppend() {
        settings = settings.withAutoAppend(!settings.isAutoAppend());
        persist();
        return settings;
    }

    public synchronized ToneSettings cycleActivePreset() {
        List<TonePreset> presets = settings.getPresets();
        int current = -1;
        for (int i = 0; i < presets.size(); i++) {
            if (presets.get(i).getId().equals(settings.getActivePresetId())) {
                current = i;
                break;
            }
        }
        settings = settings.withActivePresetId(presets.get((current + 1) % presets.size()).getId());
        persist();
        return settings;
    }

    public synchronized ToneSettings setActivePreset(String id) {
        Objects.requireNonNull(id, "id");
        if (settings.findPreset(id).isPresent()) {
            settings = settings.withActivePresetId(id);
            persist();
        }
        return settings;
    }

    public ToneComposer.ComposeResult compose(String message) {
        return ToneComposer.compose(message, getSettings());
    }

    private void persist() {
        if (!configWritable) {
            System.err.println("[EasyHomo] Config is invalid or unreadable; leaving it untouched: " + configFile);
            return;
        }
        try {
            ToneConfigStore.save(configFile, settings);
        } catch (IOException failure) {
            System.err.println("[EasyHomo] Could not save config " + configFile + ": " + failure);
        }
    }
}
