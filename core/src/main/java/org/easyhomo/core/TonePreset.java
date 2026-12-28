package org.easyhomo.core;

import java.util.Objects;

/**
 * One selectable tone suffix. IDs are stable machine keys; text is what enters chat.
 */
public final class TonePreset {
    private final String id;
    private final String label;
    private final String text;

    public TonePreset(String id, String label, String text) {
        this.id = requireNonEmpty(id, "id");
        this.label = Objects.requireNonNull(label, "label");
        this.text = requireNonEmpty(text, "text");
    }

    private static String requireNonEmpty(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        return value;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getText() {
        return text;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TonePreset)) {
            return false;
        }
        TonePreset that = (TonePreset) other;
        return id.equals(that.id) && label.equals(that.label) && text.equals(that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, label, text);
    }

    @Override
    public String toString() {
        return "TonePreset{id='" + id + "', label='" + label + "', text='" + text + "'}";
    }
}
