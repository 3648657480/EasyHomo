package org.easyhomo.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * File IO for the shared config format. Adapters only choose the config path.
 */
public final class ToneConfigStore {
    private static final long MAX_CONFIG_BYTES = 1024L * 1024L;

    public enum LoadStatus {
        VALID,
        MISSING,
        INVALID
    }

    public static final class LoadResult {
        private final ToneSettings settings;
        private final LoadStatus status;

        private LoadResult(ToneSettings settings, LoadStatus status) {
            this.settings = settings;
            this.status = status;
        }

        public ToneSettings getSettings() {
            return settings;
        }

        public LoadStatus getStatus() {
            return status;
        }

        public boolean isWritable() {
            return status != LoadStatus.INVALID;
        }
    }

    private ToneConfigStore() {
    }

    public static ToneSettings load(Path file) {
        return loadResult(file).getSettings();
    }

    public static LoadResult loadResult(Path file) {
        Objects.requireNonNull(file, "file");
        if (!Files.exists(file)) {
            ToneSettings defaults = ToneSettings.defaults();
            try {
                save(file, defaults);
            } catch (IOException ignored) {
                // A read-only game directory still remains usable in memory.
            }
            return new LoadResult(defaults, LoadStatus.MISSING);
        }
        try {
            if (Files.size(file) > MAX_CONFIG_BYTES) {
                return new LoadResult(ToneSettings.defaults(), LoadStatus.INVALID);
            }
            byte[] bytes = Files.readAllBytes(file);
            String text = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString();
            return new LoadResult(ToneConfigCodec.decodeStrict(text), LoadStatus.VALID);
        } catch (IOException | RuntimeException invalid) {
            return new LoadResult(ToneSettings.defaults(), LoadStatus.INVALID);
        }
    }

    public static void save(Path file, ToneSettings settings) throws IOException {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(settings, "settings");
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = Files.createTempFile(parent, file.getFileName().toString() + "-", ".tmp");
        try {
            Files.write(temp, ToneConfigCodec.encode(settings).getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // The atomic move already consumed it in the normal case.
            }
        }
    }
}
