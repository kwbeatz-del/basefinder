package com.basefinder.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("basefinder.json"); }
    private static BaseFinderConfig config = new BaseFinderConfig();

    private ConfigManager() {}

    public static BaseFinderConfig get() { return config; }

    public static void load() {
        try {
            Path path = path();
            if (Files.exists(path)) {
                BaseFinderConfig loaded = GSON.fromJson(Files.readString(path), BaseFinderConfig.class);
                if (loaded != null) config = loaded;
            }
        } catch (Exception e) {
            System.err.println("[BaseFinder] Failed to read config, using defaults: " + e);
            config = new BaseFinderConfig();
        }
        config.sanitize();
        save();
    }

    public static void save() {
        config.sanitize();
        try {
            Path path = path();
            Files.createDirectories(path.getParent());
            Path tmp = path.resolveSibling("basefinder.json.tmp");
            Files.writeString(tmp, GSON.toJson(config));
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[BaseFinder] Failed to save config: " + e);
        }
    }
}
