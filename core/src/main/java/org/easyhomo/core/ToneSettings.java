package org.easyhomo.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable tone state shared by all loader adapters.
 */
public final class ToneSettings {
    static final int MAX_PRESETS = 256;
    private final boolean enabled;
    private final boolean autoAppend;
    private final String activePresetId;
    private final List<TonePreset> presets;

    public ToneSettings(boolean enabled, boolean autoAppend, String activePresetId,
                        List<TonePreset> presets) {
        this.enabled = enabled;
        this.autoAppend = autoAppend;
        this.activePresetId = requireNonEmpty(activePresetId, "activePresetId");
        Objects.requireNonNull(presets, "presets");
        if (presets.isEmpty()) {
            throw new IllegalArgumentException("presets must not be empty");
        }
        if (presets.size() > MAX_PRESETS) {
            throw new IllegalArgumentException("too many presets");
        }
        List<TonePreset> copy = new ArrayList<TonePreset>(presets.size());
        Set<String> ids = new HashSet<String>();
        for (TonePreset preset : presets) {
            if (preset == null) {
                throw new NullPointerException("presets contains null");
            }
            if (!ids.add(preset.getId())) {
                throw new IllegalArgumentException("duplicate preset id: " + preset.getId());
            }
            copy.add(preset);
        }
        this.presets = Collections.unmodifiableList(copy);
    }

    private static String requireNonEmpty(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        return value;
    }

    public static ToneSettings defaults() {
        List<TonePreset> defaults = Arrays.asList(
            new TonePreset("xi", "喜", "（喜）"),
            new TonePreset("bei", "悲", "（悲）"),
            new TonePreset("nao", "恼", "（恼）"),
            new TonePreset("daxi", "大喜", "（大喜）"),
            new TonePreset("dabei", "大悲", "（大悲）"),
            new TonePreset("danao", "大恼", "（大恼）"),
            new TonePreset("wu", "雾", "（雾）")
        );
        // Auto-appending is opt-in; inserting a bracket manually is always explicit.
        return new ToneSettings(true, false, "bei", defaults);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isAutoAppend() {
        return autoAppend;
    }

    public String getActivePresetId() {
        return activePresetId;
    }

    public List<TonePreset> getPresets() {
        return presets;
    }

    public Optional<TonePreset> findPreset(String id) {
        for (TonePreset preset : presets) {
            if (preset.getId().equals(id)) {
                return Optional.of(preset);
            }
        }
        return Optional.empty();
    }

    public Optional<TonePreset> findActivePreset() {
        return findPreset(activePresetId);
    }

    public ToneSettings withEnabled(boolean value) {
        return new ToneSettings(value, autoAppend, activePresetId, presets);
    }

    public ToneSettings withAutoAppend(boolean value) {
        return new ToneSettings(enabled, value, activePresetId, presets);
    }

    public ToneSettings withActivePresetId(String id) {
        return new ToneSettings(enabled, autoAppend, id, presets);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ToneSettings)) {
            return false;
        }
        ToneSettings that = (ToneSettings) other;
        return enabled == that.enabled
            && autoAppend == that.autoAppend
            && activePresetId.equals(that.activePresetId)
            && presets.equals(that.presets);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, autoAppend, activePresetId, presets);
    }
}
