package org.HOMO.easyhomo.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("easyhomo.json");

    private static ModConfig INSTANCE;
    private static long lastLoadTime;

    public String[] brackets = {
        "",
        "（喜）",
        "（悲）",
        "（恼）",
        "（大喜）",
        "（大悲）",
        "（大恼）",
        "（雾）",
        "",
        ""
    };

    public static ModConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
            lastLoadTime = getFileModifiedTime();
        }
        return INSTANCE;
    }

    public static void tryReload() {
        long currentModified = getFileModifiedTime();
        if (currentModified > lastLoadTime) {
            INSTANCE = load();
            lastLoadTime = currentModified;
        }
    }

    private static long getFileModifiedTime() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                return Files.getLastModifiedTime(CONFIG_PATH).toMillis();
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModConfig config = GSON.fromJson(reader, ModConfig.class);
                if (config != null && config.brackets != null && config.brackets.length == 10) {
                    return config;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        ModConfig config = new ModConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
