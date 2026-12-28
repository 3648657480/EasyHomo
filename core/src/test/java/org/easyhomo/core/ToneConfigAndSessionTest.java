package org.easyhomo.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToneConfigAndSessionTest {
    @TempDir
    Path tempDir;

    @Test
    void configFormatRoundTripsUnicodeAndEscapedCharacters() {
        ToneSettings original = new ToneSettings(
            false,
            true,
            "line",
            Arrays.asList(
                new TonePreset("line", "换行", "（悲）\n（雾）"),
                new TonePreset("slash", "反斜杠", "a\\b=c")
            )
        );

        assertEquals(original, ToneConfigCodec.decode(ToneConfigCodec.encode(original)));
    }

    @Test
    void malformedOrOutdatedConfigFallsBackToDefaults() {
        assertEquals(ToneSettings.defaults(), ToneConfigCodec.decode("format=99\nenabled=false\n"));
        assertEquals(ToneSettings.defaults(), ToneConfigCodec.decode("format=1\nenabled=maybe\n"));
        assertEquals(ToneSettings.defaults(), ToneConfigCodec.decode(null));
    }

    @Test
    void storeCreatesMissingConfigWithDefaults() {
        Path file = tempDir.resolve("nested/easyhomo.properties");

        ToneSettings loaded = ToneConfigStore.load(file);

        assertEquals(ToneSettings.defaults(), loaded);
        assertTrue(Files.exists(file));
    }

    @Test
    void storeTreatsUnreadableBytesAsDefaults() throws IOException {
        Path file = tempDir.resolve("broken.properties");
        Files.write(file, new byte[]{(byte) 0xff, (byte) 0xfe, 0x00});

        assertEquals(ToneSettings.defaults(), ToneConfigStore.load(file));
    }

    @Test
    void sessionTogglesPersistAcrossInstances() {
        Path file = tempDir.resolve("easyhomo.properties");
        ToneSession first = new ToneSession(file);

        ToneSettings enabled = first.toggleEnabled();
        ToneSettings auto = first.toggleAutoAppend();
        ToneSettings active = first.cycleActivePreset();

        assertFalse(enabled.isEnabled());
        assertTrue(auto.isAutoAppend());
        assertEquals("nao", active.getActivePresetId());
        ToneSettings reloaded = new ToneSession(file).getSettings();
        assertEquals(active, reloaded);
    }

    @Test
    void cycleActivePresetWrapsAndComposeUsesItAfterReopen() {
        Path file = tempDir.resolve("easyhomo.properties");
        ToneSession session = new ToneSession(file);
        session.toggleAutoAppend();
        for (int i = 0; i < 6; i++) {
            session.cycleActivePreset();
        }

        assertEquals("xi", session.getSettings().getActivePresetId());
        session.cycleActivePreset();
        assertEquals("bei", session.getSettings().getActivePresetId());
        assertEquals("好耶（悲）", new ToneSession(file).compose("好耶").getMessage());
    }

    @Test
    void settingUnknownPresetDoesNothing() {
        Path file = tempDir.resolve("easyhomo.properties");
        ToneSession session = new ToneSession(file);

        session.setActivePreset("missing");
        assertEquals("bei", session.getSettings().getActivePresetId());
    }

    @Test
    void configWithSinglePresetCanStillBeSaved() throws IOException {
        ToneSettings single = new ToneSettings(
            true, true, "only", Collections.singletonList(new TonePreset("only", "唯一", "（唯一）"))
        );
        Path file = tempDir.resolve("single.properties");

        ToneConfigStore.save(file, single);

        assertEquals(single, ToneConfigStore.load(file));
        assertTrue(new String(Files.readAllBytes(file), StandardCharsets.UTF_8).contains("preset.0.text=（唯一）"));
    }
}
