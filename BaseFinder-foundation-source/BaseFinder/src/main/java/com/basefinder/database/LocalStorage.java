package com.basefinder.database;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** JSON persistence. Serialization happens on the caller's thread from a snapshot; disk I/O on one background thread. */
public final class LocalStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST = new TypeToken<List<Discovery>>() {}.getType();
    private static final Path DIR = FabricLoader.getInstance().getGameDir().resolve("basefinder");
    private static final Path FILE = DIR.resolve("discoveries.json");
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "BaseFinder-IO");
        t.setDaemon(true);
        return t;
    });

    private LocalStorage() {}

    public static Path dir() { return DIR; }

    public static List<Discovery> load() {
        try {
            if (Files.exists(FILE)) {
                List<Discovery> list = GSON.fromJson(Files.readString(FILE), LIST);
                if (list != null) {
                    List<Discovery> normalized = new ArrayList<>();
                    for (Discovery discovery : list) {
                        if (discovery != null) {
                            discovery.normalize();
                            normalized.add(discovery);
                        }
                    }
                    return normalized;
                }
            }
        } catch (Exception e) {
            System.err.println("[BaseFinder] Failed to read discoveries: " + e);
        }
        return new ArrayList<>();
    }

    public static void saveAsync(List<Discovery> snapshot) {
        final String json = GSON.toJson(snapshot, LIST);
        IO.submit(() -> {
            try {
                Files.createDirectories(DIR);
                Path tmp = FILE.resolveSibling("discoveries.json.tmp");
                Files.writeString(tmp, json);
                Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.err.println("[BaseFinder] Failed to save discoveries: " + e);
            }
        });
    }
}
