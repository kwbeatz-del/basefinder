package com.basefinder.scanner;

import com.basefinder.config.ConfigManager;
import com.basefinder.database.Discovery;

import java.util.EnumSet;
import java.util.Set;

/**
 * Independent scoring engine. Each distinct observation type contributes its weight once;
 * repeated sightings of the same type add the REPEATED_OBSERVATION weight once. Capped at 100.
 * A score is a heuristic, never proof of a player base.
 */
public final class SuspicionEngine {
    public enum Observation {
        UNUSUAL_ARRANGEMENT, ARTIFICIAL_LIGHTING, PLAYER_PATH, CROP_FARM,
        PORTAL_INFRASTRUCTURE, MULTIPLE_BUILDINGS, REPEATED_OBSERVATION
    }

    public enum Confidence {
        LOW, MODERATE, HIGH, VERY_HIGH;

        public static Confidence fromScore(int score) {
            if (score >= 75) return VERY_HIGH;
            if (score >= 50) return HIGH;
            if (score >= 25) return MODERATE;
            return LOW;
        }
    }

    private SuspicionEngine() {}

    public static void rescore(Discovery d) {
        if (!ConfigManager.get().suspicionScoring) {
            d.score = 0;
            d.confidence = Confidence.LOW.name();
            return;
        }
        Set<Observation> distinct = EnumSet.noneOf(Observation.class);
        boolean repeated = false;
        for (String e : d.evidence) {
            try {
                Observation o = Observation.valueOf(e);
                if (o == Observation.REPEATED_OBSERVATION) { repeated = true; continue; }
                if (!distinct.add(o)) repeated = true;
            } catch (IllegalArgumentException ignored) { /* manual/unknown evidence label */ }
        }
        int total = 0;
        for (Observation o : distinct) total += weight(o);
        if (repeated) total += weight(Observation.REPEATED_OBSERVATION);
        d.score = Math.max(0, Math.min(100, total));
        d.confidence = Confidence.fromScore(d.score).name();
    }

    private static int weight(Observation o) {
        return ConfigManager.get().weights.getOrDefault(o.name(), 0);
    }
}
