package org.easyhomo.core;

import java.util.Objects;
import java.util.Optional;

/**
 * Deterministic chat and editor transforms. It intentionally knows nothing about Minecraft.
 */
public final class ToneComposer {
    public static final int DEFAULT_MAX_MESSAGE_LENGTH = 256;

    private ToneComposer() {
    }

    public static ComposeResult compose(String message, ToneSettings settings) {
        return compose(message, settings, DEFAULT_MAX_MESSAGE_LENGTH);
    }

    /**
     * Applies the configured suffix to an outgoing message without mutating the input.
     * When a message cannot be decorated safely, it is returned exactly as entered.
     */
    public static ComposeResult compose(String message, ToneSettings settings, int maxLength) {
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(settings, "settings");
        requireNonNegative(maxLength);

        if (!settings.isEnabled()) {
            return ComposeResult.unchanged(message, ComposeStatus.DISABLED);
        }
        if (!settings.isAutoAppend()) {
            return ComposeResult.unchanged(message, ComposeStatus.AUTO_APPEND_OFF);
        }
        if (message.startsWith("/")) {
            return ComposeResult.unchanged(message, ComposeStatus.COMMAND);
        }
        if (isBlank(message)) {
            return ComposeResult.unchanged(message, ComposeStatus.BLANK);
        }
        Optional<TonePreset> active = settings.findActivePreset();
        if (!active.isPresent()) {
            return ComposeResult.unchanged(message, ComposeStatus.NO_ACTIVE_PRESET);
        }

        String suffix = active.get().getText();
        if (!TonePreset.isValidChatText(suffix)) {
            return ComposeResult.unchanged(message, ComposeStatus.INVALID_PRESET);
        }
        if (message.endsWith(suffix)) {
            return ComposeResult.unchanged(message, ComposeStatus.ALREADY_SUFFIXED);
        }
        if ((long) message.length() + suffix.length() > maxLength) {
            return ComposeResult.unchanged(message, ComposeStatus.TOO_LONG);
        }
        return ComposeResult.changed(message + suffix, ComposeStatus.APPENDED);
    }

    public static InsertResult insertAtCursor(String text, int cursor, String snippet, int maxLength) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(snippet, "snippet");
        requireNonNegative(maxLength);

        int safeCursor = Math.max(0, Math.min(cursor, text.length()));
        if (safeCursor > 0 && safeCursor < text.length()
            && Character.isHighSurrogate(text.charAt(safeCursor - 1))
            && Character.isLowSurrogate(text.charAt(safeCursor))) {
            safeCursor--;
        }
        if (snippet.isEmpty()) {
            return InsertResult.unchanged(text, safeCursor, InsertStatus.EMPTY_SNIPPET);
        }
        if (!TonePreset.isValidChatText(snippet)) {
            return InsertResult.unchanged(text, safeCursor, InsertStatus.INVALID_TEXT);
        }
        if ((long) text.length() + snippet.length() > maxLength) {
            return InsertResult.unchanged(text, safeCursor, InsertStatus.TOO_LONG);
        }

        String updated = text.substring(0, safeCursor) + snippet + text.substring(safeCursor);
        return InsertResult.changed(updated, safeCursor + snippet.length(), InsertStatus.INSERTED);
    }

    private static void requireNonNegative(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("maxLength must be >= 0");
        }
    }

    private static boolean isBlank(String message) {
        return message.codePoints().allMatch(cp -> Character.isWhitespace(cp) || Character.isSpaceChar(cp));
    }

    public enum ComposeStatus {
        APPENDED,
        DISABLED,
        AUTO_APPEND_OFF,
        COMMAND,
        BLANK,
        NO_ACTIVE_PRESET,
        INVALID_PRESET,
        ALREADY_SUFFIXED,
        TOO_LONG
    }

    public static final class ComposeResult {
        private final String message;
        private final ComposeStatus status;

        private ComposeResult(String message, ComposeStatus status) {
            this.message = message;
            this.status = status;
        }

        private static ComposeResult changed(String message, ComposeStatus status) {
            return new ComposeResult(message, status);
        }

        private static ComposeResult unchanged(String message, ComposeStatus status) {
            return new ComposeResult(message, status);
        }

        public String getMessage() {
            return message;
        }

        public ComposeStatus getStatus() {
            return status;
        }

        public boolean isChanged() {
            return status == ComposeStatus.APPENDED;
        }
    }

    public enum InsertStatus {
        INSERTED,
        EMPTY_SNIPPET,
        INVALID_TEXT,
        TOO_LONG
    }

    public static final class InsertResult {
        private final String text;
        private final int cursor;
        private final InsertStatus status;

        private InsertResult(String text, int cursor, InsertStatus status) {
            this.text = text;
            this.cursor = cursor;
            this.status = status;
        }

        private static InsertResult changed(String text, int cursor, InsertStatus status) {
            return new InsertResult(text, cursor, status);
        }

        private static InsertResult unchanged(String text, int cursor, InsertStatus status) {
            return new InsertResult(text, cursor, status);
        }

        public String getText() {
            return text;
        }

        public int getCursor() {
            return cursor;
        }

        public InsertStatus getStatus() {
            return status;
        }

        public boolean isChanged() {
            return status == InsertStatus.INSERTED;
        }
    }
}
