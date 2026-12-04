package com.basefinder.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

/** Plain data object serialized to JSON. Public fields so Gson handles it with no extra setup. */
public class BaseFinderConfig {
    // Feature switches (each independent; implementations are wired in later milestones).
    public boolean terrainScanner = true;
    public boolean structureDetector = true;
    public boolean portalTracker = true;
    public boolean suspicionScoring = true;
    public boolean radar = true;
    public boolean seedAnalysis = true;
    public List<Long> seedCandidates = new ArrayList<>();
    public boolean evidenceCamera = true;
    public boolean investigationHistory = true;
    public boolean soundNotifications = true;

    // Notifications
    public float soundVolume = 0.6f;
    public String highSound = "BASEFINDER_PING";
    public String veryHighSound = "BASEFINDER_DOUBLE";
    public int soundMinScore = 75;
    public int veryHighScore = 90;
    public int cooldownSeconds = 10;
    public boolean notifyOnEscalation = true;
    public boolean visualAlert = true;

    // Scoring weights
    public Map<String, Integer> weights = defaultWeights();

    // Performance / storage
    public int discoveryHistoryLimit = 2000;
    public double mergeRadiusBlocks = 32.0;

    // HUD
    public boolean hudVisible = true;

    /** Repairs missing, malformed, or out-of-range values loaded from older/manual JSON edits. */
    public void sanitize() {
        if (weights == null) weights = defaultWeights();
        if (seedCandidates == null) seedCandidates = new ArrayList<>();
        seedCandidates.removeIf(value -> value == null);
        if (seedCandidates.size() > 1000) seedCandidates = new ArrayList<>(seedCandidates.subList(0, 1000));
        Map<String, Integer> merged = defaultWeights();
        for (Map.Entry<String, Integer> entry : weights.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                merged.put(entry.getKey(), clamp(entry.getValue(), 0, 100));
            }
        }
        weights = merged;

        if (!Float.isFinite(soundVolume)) soundVolume = 0.6f;
        soundVolume = Math.max(0.0f, Math.min(1.0f, soundVolume));
        if (!isSoundChoice(highSound)) highSound = "BASEFINDER_PING";
        if (!isSoundChoice(veryHighSound)) veryHighSound = "BASEFINDER_DOUBLE";

        soundMinScore = clamp(soundMinScore, 0, 100);
        veryHighScore = clamp(veryHighScore, soundMinScore, 100);
        cooldownSeconds = clamp(cooldownSeconds, 0, 3600);
        discoveryHistoryLimit = clamp(discoveryHistoryLimit, 10, 100000);
        if (!Double.isFinite(mergeRadiusBlocks)) mergeRadiusBlocks = 32.0;
        mergeRadiusBlocks = Math.max(4.0, Math.min(512.0, mergeRadiusBlocks));
    }

    private static boolean isSoundChoice(String value) {
        return "BASEFINDER_PING".equals(value)
                || "BASEFINDER_DOUBLE".equals(value)
                || "VANILLA_XP".equals(value);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static Map<String, Integer> defaultWeights() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("UNUSUAL_ARRANGEMENT", 5);
        m.put("ARTIFICIAL_LIGHTING", 5);
        m.put("PLAYER_PATH", 10);
        m.put("CROP_FARM", 20);
        m.put("PORTAL_INFRASTRUCTURE", 20);
        m.put("MULTIPLE_BUILDINGS", 25);
        m.put("REPEATED_OBSERVATION", 15);
        return m;
    }
}
