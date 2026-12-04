package com.basefinder.scanner;

import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;

import java.util.List;

/** Links portal observations when their coordinates match the vanilla 8:1 Overworld/Nether scale. */
public final class PortalTracker {
    private static final double MAX_HORIZONTAL_ERROR = 24.0;
    private static final double MAX_VERTICAL_ERROR = 64.0;

    private PortalTracker() {}

    public static void observe(Discovery current) {
        if (current == null || !current.evidence.contains(SuspicionEngine.Observation.PORTAL_INFRASTRUCTURE.name())) return;
        if (!current.linkedPortalId.isBlank()) return;
        List<Discovery> all = DiscoveryManager.all();
        for (Discovery other : all) {
            if (other == current || !other.linkedPortalId.isBlank()) continue;
            if (!other.evidence.contains(SuspicionEngine.Observation.PORTAL_INFRASTRUCTURE.name())) continue;
            if (!isExpectedPair(current, other)) continue;
            current.linkedPortalId = other.id;
            other.linkedPortalId = current.id;
            DiscoveryManager.save();
            return;
        }
    }

    private static boolean isExpectedPair(Discovery a, Discovery b) {
        boolean aOverworld = "minecraft:overworld".equals(a.dimension);
        boolean aNether = "minecraft:the_nether".equals(a.dimension);
        boolean bOverworld = "minecraft:overworld".equals(b.dimension);
        boolean bNether = "minecraft:the_nether".equals(b.dimension);
        if (!((aOverworld && bNether) || (aNether && bOverworld))) return false;

        double expectedX = aOverworld ? b.x * 8.0 : b.x / 8.0;
        double expectedZ = aOverworld ? b.z * 8.0 : b.z / 8.0;
        double dx = a.x - expectedX;
        double dz = a.z - expectedZ;
        return dx * dx + dz * dz <= MAX_HORIZONTAL_ERROR * MAX_HORIZONTAL_ERROR
                && Math.abs(a.y - b.y) <= MAX_VERTICAL_ERROR;
    }
}
