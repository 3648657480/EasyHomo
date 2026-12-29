package org.easyhomo.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small, dependency-free text format used by every loader. One line per value,
 * UTF-8, human editable. Unknown or malformed files fall back as a whole.
 */
public final class ToneConfigCodec {
    public static final int FORMAT_VERSION = 1;
    private static final int MAX_PRESETS = ToneSettings.MAX_PRESETS;

    private ToneConfigCodec() {
    }

    public static String encode(ToneSettings settings) {
        StringBuilder out = new StringBuilder(512);
        out.append("# EasyHomo config\n");
        line(out, "format", Integer.toString(FORMAT_VERSION));
        line(out, "enabled", Boolean.toString(settings.isEnabled()));
        line(out, "autoAppend", Boolean.toString(settings.isAutoAppend()));
        line(out, "activePreset", settings.getActivePresetId());
        List<TonePreset> presets = settings.getPresets();
        line(out, "presetCount", Integer.toString(presets.size()));
        for (int i = 0; i < presets.size(); i++) {
            TonePreset preset = presets.get(i);
            line(out, "preset." + i + ".id", preset.getId());
            line(out, "preset." + i + ".label", preset.getLabel());
            line(out, "preset." + i + ".text", preset.getText());
        }
        return out.toString();
    }

    public static ToneSettings decode(String source) {
        if (source == null) {
            return ToneSettings.defaults();
        }
        try {
            return decodeStrict(source);
        } catch (RuntimeException invalid) {
            return ToneSettings.defaults();
        }
    }

    /**
     * Parses without silently falling back. The store uses this distinction to
     * avoid overwriting a malformed or newer config after a hotkey is pressed.
     */
    static ToneSettings decodeStrict(String source) {
        if (source == null) {
            throw new IllegalArgumentException("config is null");
        }
        if (source.startsWith("\uFEFF")) {
            source = source.substring(1);
        }
        Map<String, String> values = new LinkedHashMap<String, String>();
        String[] lines = source.split("\\r?\\n");
        for (String raw : lines) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int separator = raw.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            values.put(raw.substring(0, separator).trim(), unescape(raw.substring(separator + 1)));
        }
        if (!Integer.toString(FORMAT_VERSION).equals(values.get("format"))) {
            throw new IllegalArgumentException("unsupported config format");
        }
        boolean enabled = parseBoolean(values.get("enabled"));
        boolean autoAppend = parseBoolean(values.get("autoAppend"));
        String active = values.get("activePreset");
        if (active == null || active.isEmpty()) {
            throw new IllegalArgumentException("missing active preset");
        }
        int count = Integer.parseInt(values.get("presetCount"));
        if (count < 1 || count > MAX_PRESETS) {
            throw new IllegalArgumentException("invalid preset count");
        }
        List<TonePreset> presets = new ArrayList<TonePreset>(count);
        for (int i = 0; i < count; i++) {
            String id = values.get("preset." + i + ".id");
            String label = values.get("preset." + i + ".label");
            String text = values.get("preset." + i + ".text");
            if (id == null || label == null || text == null) {
                throw new IllegalArgumentException("incomplete preset " + i);
            }
            presets.add(new TonePreset(id, label, text));
        }
        return new ToneSettings(enabled, autoAppend, active, presets);
    }

    private static boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("not a boolean");
    }

    private static void line(StringBuilder out, String key, String value) {
        out.append(key).append('=').append(escape(value)).append('\n');
    }

    private static String escape(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                default:
                    out.append(c);
            }
        }
        return out.toString();
    }

    private static String unescape(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != '\\' || i + 1 >= value.length()) {
                out.append(c);
                continue;
            }
            char next = value.charAt(++i);
            switch (next) {
                case 'n':
                    out.append('\n');
                    break;
                case 'r':
                    out.append('\r');
                    break;
                case '\\':
                    out.append('\\');
                    break;
                default:
                    out.append('\\').append(next);
            }
        }
        return out.toString();
    }
}
