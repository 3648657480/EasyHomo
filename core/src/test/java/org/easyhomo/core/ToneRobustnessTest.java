package org.easyhomo.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ToneRobustnessTest {
    @TempDir
    Path tempDir;

    @Test
    void missingActivePresetCyclesToFirstPreset() throws IOException {
        Path file = tempDir.resolve("easyhomo.properties");
        Files.write(file, ("format=1\nenabled=true\nautoAppend=true\nactivePreset=missing\n"
            + "presetCount=2\npreset.0.id=a\npreset.0.label=A\npreset.0.text=A\n"
            + "preset.1.id=b\npreset.1.label=B\npreset.1.text=B\n").getBytes(StandardCharsets.UTF_8));

        ToneSession session = new ToneSession(file);

        assertEquals("a", session.cycleActivePreset().getActivePresetId());
        assertEquals("helloA", session.compose("hello").getMessage());
    }

    @Test
    void unicodeWhitespaceIsNotDecorated() {
        ToneSettings settings = ToneSettings.defaults().withAutoAppend(true);

        assertEquals(ToneComposer.ComposeStatus.BLANK,
            ToneComposer.compose("\u3000", settings).getStatus());
    }

    @Test
    void insertDoesNotSplitSurrogatePair() {
        ToneComposer.InsertResult result = ToneComposer.insertAtCursor("\uD83D\uDE00", 1, "x", 10);

        assertEquals("x\uD83D\uDE00", result.getText());
        assertEquals(1, result.getCursor());
    }

    @Test
    void settingsRejectMorePresetsThanCodecAccepts() {
        List<TonePreset> presets = new ArrayList<TonePreset>();
        for (int i = 0; i < ToneSettings.MAX_PRESETS + 1; i++) {
            presets.add(new TonePreset("p" + i, "p" + i, "t" + i));
        }

        assertThrows(IllegalArgumentException.class,
            () -> new ToneSettings(true, false, "p0", presets));
    }

    @Test
    void oversizedConfigIsRejectedWithoutBeingRewritten() throws IOException {
        Path file = tempDir.resolve("oversized.properties");
        byte[] original = new byte[1024 * 1024 + 1];
        Arrays.fill(original, (byte) 'a');
        Files.write(file, original);

        ToneSession session = new ToneSession(file);
        session.toggleEnabled();

        assertFalse(ToneConfigStore.loadResult(file).isWritable());
        assertArrayEquals(original, Files.readAllBytes(file));
    }
}
