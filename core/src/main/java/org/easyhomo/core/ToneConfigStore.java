package org.easyhomo.core;

import java.io.IOException;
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
    private ToneConfigStore() {
    }

    public static ToneSettings load(Path file) {
        Objects.requireNonNull(file, "file");
        if (!Files.exists(file)) {
            ToneSettings defaults = ToneSettings.defaults();
            try {
                save(file, defaults);
            } catch (IOException ignored) {
                // A read-only game directory still remains usable in memory.
            }
            return defaults;
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            return ToneConfigCodec.decode(new String(bytes, StandardCharsets.UTF_8));
        } catch (IOException invalid) {
            return ToneSettings.defaults();
        }
    }

    public static void save(Path file, ToneSettings settings) throws IOException {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(settings, "settings");
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = file.resolveSibling(file.getFileName().toString() + ".tmp");
        Files.write(temp, ToneConfigCodec.encode(settings).getBytes(StandardCharsets.UTF_8));
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException unsupported) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
