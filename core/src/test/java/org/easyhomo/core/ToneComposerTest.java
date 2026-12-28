package org.easyhomo.core;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToneComposerTest {
    private static final ToneSettings AUTO_BEI = ToneSettings.defaults()
        .withEnabled(true)
        .withAutoAppend(true)
        .withActivePresetId("bei");

    @Test
    void appendsActiveSuffixToOrdinaryMessage() {
        ToneComposer.ComposeResult result = ToneComposer.compose("这下真绷不住了", AUTO_BEI);

        assertEquals("这下真绷不住了（悲）", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.APPENDED, result.getStatus());
        assertTrue(result.isChanged());
    }

    @Test
    void defaultsDoNotAppendWithoutExplicitOptIn() {
        ToneComposer.ComposeResult result = ToneComposer.compose("你好", ToneSettings.defaults());

        assertEquals("你好", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.AUTO_APPEND_OFF, result.getStatus());
        assertFalse(result.isChanged());
    }

    @Test
    void disabledMasterSwitchSuppressesAutoAppend() {
        ToneComposer.ComposeResult result = ToneComposer.compose("草", AUTO_BEI.withEnabled(false));

        assertEquals("草", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.DISABLED, result.getStatus());
    }

    @Test
    void leavesSlashCommandsUntouched() {
        ToneComposer.ComposeResult result = ToneComposer.compose("/home（悲）", AUTO_BEI);

        assertEquals("/home（悲）", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.COMMAND, result.getStatus());
    }

    @Test
    void leavesBlankMessagesUntouched() {
        ToneComposer.ComposeResult result = ToneComposer.compose("  \t ", AUTO_BEI);

        assertEquals("  \t ", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.BLANK, result.getStatus());
    }

    @Test
    void doesNotDuplicateTheActiveSuffix() {
        ToneComposer.ComposeResult result = ToneComposer.compose("好耶（悲）", AUTO_BEI);

        assertEquals("好耶（悲）", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.ALREADY_SUFFIXED, result.getStatus());
    }

    @Test
    void canAppendACompoundSuffixAndPreserveUnicode() {
        TonePreset compound = new TonePreset("mix", "悲雾", "（悲）（雾）");
        ToneSettings settings = new ToneSettings(true, true, "mix",
            Collections.singletonList(compound));

        ToneComposer.ComposeResult result = ToneComposer.compose("草", settings);

        assertEquals("草（悲）（雾）", result.getMessage());
    }

    @Test
    void fallsBackToOriginalWhenActivePresetIsMissing() {
        ToneComposer.ComposeResult result = ToneComposer.compose("草", AUTO_BEI.withActivePresetId("missing"));

        assertEquals("草", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.NO_ACTIVE_PRESET, result.getStatus());
    }

    @Test
    void refusesToExceedTheChatLimitInsteadOfTruncating() {
        ToneSettings settings = AUTO_BEI;

        ToneComposer.ComposeResult result = ToneComposer.compose("12345", settings, 7);

        assertEquals("12345", result.getMessage());
        assertEquals(ToneComposer.ComposeStatus.TOO_LONG, result.getStatus());
    }

    @Test
    void insertsAtBeginningMiddleAndEnd() {
        assertEquals("（悲）abc", ToneComposer.insertAtCursor("abc", 0, "（悲）", 256).getText());
        assertEquals("ab（悲）c", ToneComposer.insertAtCursor("abc", 2, "（悲）", 256).getText());
        assertEquals("abc（悲）", ToneComposer.insertAtCursor("abc", 3, "（悲）", 256).getText());
    }

    @Test
    void insertionMovesCursorAfterInsertedText() {
        ToneComposer.InsertResult result = ToneComposer.insertAtCursor("ab", 1, "（大喜）", 256);

        assertEquals("a（大喜）b", result.getText());
        assertEquals(5, result.getCursor());
        assertEquals(ToneComposer.InsertStatus.INSERTED, result.getStatus());
        assertTrue(result.isChanged());
    }

    @Test
    void insertionClampsCursorToExistingText() {
        assertEquals("abc（悲）", ToneComposer.insertAtCursor("abc", 999, "（悲）", 256).getText());
        assertEquals("（悲）abc", ToneComposer.insertAtCursor("abc", -5, "（悲）", 256).getText());
    }

    @Test
    void emptySnippetLeavesTextAndCursorUnchanged() {
        int cursor = 2;
        ToneComposer.InsertResult result = ToneComposer.insertAtCursor("abc", cursor, "", 256);

        assertEquals("abc", result.getText());
        assertEquals(cursor, result.getCursor());
        assertEquals(ToneComposer.InsertStatus.EMPTY_SNIPPET, result.getStatus());
    }

    @Test
    void insertionRefusesToOverflowTheChatLimit() {
        ToneComposer.InsertResult result = ToneComposer.insertAtCursor("abc", 1, "（悲）", 3);

        assertEquals("abc", result.getText());
        assertEquals(1, result.getCursor());
        assertEquals(ToneComposer.InsertStatus.TOO_LONG, result.getStatus());
    }

    @Test
    void settingsValidateIdentifiersAndPresets() {
        List<TonePreset> duplicateIds = Arrays.asList(
            new TonePreset("same", "a", "（a）"),
            new TonePreset("same", "b", "（b）")
        );

        assertThrows(IllegalArgumentException.class,
            () -> new ToneSettings(true, true, "same", duplicateIds));
        assertThrows(IllegalArgumentException.class,
            () -> new TonePreset("", "x", "（x）"));
        assertThrows(IllegalArgumentException.class,
            () -> ToneComposer.compose("x", AUTO_BEI, -1));
    }
}
