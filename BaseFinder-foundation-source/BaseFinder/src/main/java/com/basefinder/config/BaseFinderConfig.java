package com.basefinder.config;

import java.util.LinkedHashMap;
import java.util.Map;

/** Plain data object serialized to JSON. Public fields so Gson handles it with no extra setup. */
public class BaseFinderConfig {
    // Feature switches (each independent)
    public boolean terrainScanner = true;
    public boolean structureDetector = true;
    public boolean portalTracker = true;
    public boolean suspicionScoring = true;
    public boolean radar = true;
    public boolean seedAnalysis = true;
    public boolean evidenceCamera = true;
    public boolean investigationHistory = true;
    public boolean soundNotifications = true;

    // Notifications
    public float soundVolume = 0.6f;               // 0..1
    public String highSound = "BASEFINDER_PING";   // BASEFINDER_PING | BASEFINDER_DOUBLE | VANILLA_XP
    public String veryHighSound = "BASEFINDER_DOUBLE";
    public int soundMinScore = 75;                 // default trigger
    public int veryHighScore = 90;                 // separate sound at/above this
    public int cooldownSeconds = 10;
    public boolean notifyOnEscalation = true;
    public boolean visualAlert = true;

    // Scoring weights (configurable)
    public Map<String, Integer> weights = defaultWeights();

    // Performance / storage
    public int discoveryHistoryLimit = 2000;
    public double mergeRadiusBlocks = 32.0;

    // HUD (rendering arrives in a later stage)
    public boolean hudVisible = true;

    public static Map<String, Integer> defaultWeights() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("UNUSUAL_ARRANGEMENT", 5);
        m.put("ARTIFICIAL_LIGHTING", 5);
        m.put("PLAYER_PATH", 10);
        m.put("CROP_FARM", 15);
        m.put("PORTAL_INFRASTRUCTURE", 15);
        m.put("MULTIPLE_BUILDINGS", 20);
        m.put("REPEATED_OBSERVATION", 10);
        return m;
    }
}
