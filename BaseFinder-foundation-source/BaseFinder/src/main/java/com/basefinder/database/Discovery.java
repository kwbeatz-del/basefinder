package com.basefinder.database;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Discovery {
    public enum Status { NEW, INVESTIGATING, VISITED, DISMISSED }

    public String id = UUID.randomUUID().toString().substring(0, 8);
    public int x, y, z;
    public String dimension = "minecraft:overworld";
    public int score;
    public String confidence = "LOW";
    public List<String> evidence = new ArrayList<>();
    public long discoveredAt = System.currentTimeMillis();
    public String screenshot = "";
    public String notes = "";
    public Status status = Status.NEW;

    // Notification state (persisted so alerts survive restarts)
    public int notifiedLevel = 0;       // 0 none, 1 high, 2 very high
    public long lastNotifiedAt = 0L;

    public double distanceSqTo(int ox, int oy, int oz) {
        double dx = x - ox, dy = y - oy, dz = z - oz;
        return dx * dx + dy * dy + dz * dz;
    }
}
