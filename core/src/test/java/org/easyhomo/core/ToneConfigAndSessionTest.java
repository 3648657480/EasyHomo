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
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
                new TonePreset("line", "换行\n标签", "（悲）"),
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

    @Test
    void invalidConfigIsNotOverwrittenByHotkeys() throws IOException {
        Path file = tempDir.resolve("invalid.properties");
        byte[] original = "format=99\nenabled=false\n".getBytes(StandardCharsets.UTF_8);
        Files.write(file, original);

        ToneSession session = new ToneSession(file);
        session.toggleEnabled();
        session.toggleAutoAppend();
        session.cycleActivePreset();

        assertArrayEquals(original, Files.readAllBytes(file));
    }

    @Test
    void invalidUtf8InOneValueIsNotSilentlyRewritten() throws IOException {
        Path file = tempDir.resolve("broken-value.properties");
        byte[] prefix = "format=1\nenabled=true\nautoAppend=false\nactivePreset=x\npresetCount=1\npreset.0.id=x\npreset.0.label=x\npreset.0.text=".getBytes(StandardCharsets.UTF_8);
        byte[] original = new byte[prefix.length + 2];
        System.arraycopy(prefix, 0, original, 0, prefix.length);
        original[prefix.length] = (byte) 0xff;
        original[prefix.length + 1] = '\n';
        Files.write(file, original);

        ToneSession session = new ToneSession(file);
        session.toggleAutoAppend();

        assertArrayEquals(original, Files.readAllBytes(file));
        assertFalse(ToneConfigStore.loadResult(file).isWritable());
    }

    @Test
    void configParsingKeepsTrailingSpacesAndAcceptsBom() {
        String source = "\uFEFFformat=1\nenabled=true\nautoAppend=false\nactivePreset=x\n"
            + "presetCount=1\npreset.0.id=x\npreset.0.label=x\npreset.0.text=（喜） \n";

        ToneSettings decoded = ToneConfigCodec.decode(source);

        assertEquals("（喜） ", decoded.getPresets().get(0).getText());
    }

    @Test
    void presetTextRejectsUnsafeChatCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new TonePreset("x", "x", "a\nb"));
        assertThrows(IllegalArgumentException.class, () -> new TonePreset("x", "x", "a\u00A7b"));
        assertThrows(IllegalArgumentException.class, () -> new TonePreset("x", "x", "a\u007Fb"));
        assertThrows(IllegalArgumentException.class, () -> new TonePreset("x", "x", "a\uD83D"));
        assertThrows(IllegalArgumentException.class, () -> new TonePreset("x", "x", "a\uDE00"));
        assertTrue(TonePreset.isValidChatText("（悲）"));
        assertEquals(ToneComposer.InsertStatus.INVALID_TEXT,
            ToneComposer.insertAtCursor("abc", 1, "\n", 10).getStatus());
    }
}
