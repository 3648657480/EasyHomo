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
        if (!isValidChatText(this.text)) {
            throw new IllegalArgumentException("text contains characters that are not allowed in chat");
        }
    }

    private static String requireNonEmpty(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        return value;
    }

    /**
     * Minecraft rejects section signs, control characters and unpaired UTF-16 surrogates
     * in outgoing chat. Do not allow a preset that could get the player disconnected.
     */
    public static boolean isValidChatText(String value) {
        if (value == null) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\u00A7' || c < ' ' || c == '\u007F') {
                return false;
            }
            if (Character.isHighSurrogate(c)) {
                if (i + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(i + 1))) {
                    return false;
                }
                i++;
            } else if (Character.isLowSurrogate(c)) {
                return false;
            }
        }
        return true;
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
