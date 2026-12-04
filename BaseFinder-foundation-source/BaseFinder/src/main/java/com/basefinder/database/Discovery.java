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
    public String linkedPortalId = "";
    public String notes = "";
    public Status status = Status.NEW;

    // Notification state (persisted so alerts survive restarts)
    public int notifiedLevel = 0;
    public long lastNotifiedAt = 0L;

    /** Repairs nullable fields from old or hand-edited discovery JSON. */
    public void normalize() {
        if (id == null || id.isBlank()) id = UUID.randomUUID().toString().substring(0, 8);
        if (dimension == null || dimension.isBlank()) dimension = "minecraft:overworld";
        if (confidence == null || confidence.isBlank()) confidence = "LOW";
        if (evidence == null) evidence = new ArrayList<>();
        if (screenshot == null) screenshot = "";
        if (linkedPortalId == null) linkedPortalId = "";
        if (notes == null) notes = "";
        if (status == null) status = Status.NEW;
        score = Math.max(0, Math.min(100, score));
        notifiedLevel = Math.max(0, Math.min(2, notifiedLevel));
    }

    public double distanceSqTo(int ox, int oy, int oz) {
        double dx = x - ox, dy = y - oy, dz = z - oz;
        return dx * dx + dy * dy + dz * dz;
    }
}
