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
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("basefinder.json");
    private static BaseFinderConfig config = new BaseFinderConfig();

    private ConfigManager() {}

    public static BaseFinderConfig get() { return config; }

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                BaseFinderConfig loaded = GSON.fromJson(Files.readString(PATH), BaseFinderConfig.class);
                if (loaded != null) config = loaded;
                if (config.weights == null) config.weights = BaseFinderConfig.defaultWeights();
            }
        } catch (Exception e) {
            System.err.println("[BaseFinder] Failed to read config, using defaults: " + e);
            config = new BaseFinderConfig();
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Path tmp = PATH.resolveSibling("basefinder.json.tmp");
            Files.writeString(tmp, GSON.toJson(config));
            Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[BaseFinder] Failed to save config: " + e);
        }
    }
}
