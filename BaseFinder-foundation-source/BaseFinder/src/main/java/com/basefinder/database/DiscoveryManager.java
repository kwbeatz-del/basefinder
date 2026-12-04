package com.basefinder.database;

import com.basefinder.config.ConfigManager;
import com.basefinder.scanner.SuspicionEngine;

import java.util.ArrayList;
import java.util.List;

/** Client-thread-only manager. Merges nearby observations into one discovery. */
public final class DiscoveryManager {
    private static final List<Discovery> DISCOVERIES = new ArrayList<>();

    private DiscoveryManager() {}

    public static void load() {
        DISCOVERIES.clear();
        if (ConfigManager.get().investigationHistory) DISCOVERIES.addAll(LocalStorage.load());
    }

    public static List<Discovery> all() { return List.copyOf(DISCOVERIES); }

    public static void save() {
        if (ConfigManager.get().investigationHistory) LocalStorage.saveAsync(new ArrayList<>(DISCOVERIES));
    }

    /** Finds an existing discovery within merge radius in the same dimension, or creates one. */
    public static Discovery findOrCreate(int x, int y, int z, String dimension) {
        double r = ConfigManager.get().mergeRadiusBlocks;
        double r2 = r * r;
        for (Discovery d : DISCOVERIES) {
            if (d.dimension.equals(dimension) && d.distanceSqTo(x, y, z) <= r2) return d;
        }
        Discovery d = new Discovery();
        d.x = x; d.y = y; d.z = z; d.dimension = dimension;
        DISCOVERIES.add(d);
        enforceLimit();
        return d;
    }

    /** Adds an observation and rescores the discovery. */
    public static Discovery addObservation(int x, int y, int z, String dimension, SuspicionEngine.Observation obs) {
        Discovery d = findOrCreate(x, y, z, dimension);
        boolean repeated = d.evidence.contains(obs.name());
        if (!repeated) d.evidence.add(obs.name());
        else if (!d.evidence.contains(SuspicionEngine.Observation.REPEATED_OBSERVATION.name())) {
            d.evidence.add(SuspicionEngine.Observation.REPEATED_OBSERVATION.name());
        }
        SuspicionEngine.rescore(d);
        save();
        return d;
    }

    public static boolean delete(String id) {
        boolean removed = DISCOVERIES.removeIf(d -> d.id.equals(id));
        if (removed) save();
        return removed;
    }

    private static void enforceLimit() {
        int limit = Math.max(10, ConfigManager.get().discoveryHistoryLimit);
        while (DISCOVERIES.size() > limit) {
            Discovery victim = null;
            for (Discovery d : DISCOVERIES) {
                if (d.status == Discovery.Status.DISMISSED) { victim = d; break; }
            }
            DISCOVERIES.remove(victim != null ? victim : DISCOVERIES.get(0));
        }
    }
}
