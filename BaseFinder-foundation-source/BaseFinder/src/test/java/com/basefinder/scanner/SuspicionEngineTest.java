package com.basefinder.scanner;

import com.basefinder.config.ConfigManager;
import com.basefinder.database.Discovery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SuspicionEngineTest {
    @BeforeEach
    void resetConfig() {
        ConfigManager.get().suspicionScoring = true;
        ConfigManager.get().weights = com.basefinder.config.BaseFinderConfig.defaultWeights();
    }

    @Test
    void defaultWeightsCanReachVeryHighThreshold() {
        assertEquals(100, ConfigManager.get().weights.values().stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void distinctEvidenceContributesItsWeightOnce() {
        Discovery discovery = new Discovery();
        discovery.evidence.add("UNUSUAL_ARRANGEMENT");
        discovery.evidence.add("PLAYER_PATH");
        discovery.evidence.add("PLAYER_PATH");

        SuspicionEngine.rescore(discovery);

        assertEquals(30, discovery.score);
        assertEquals("MODERATE", discovery.confidence);
    }

    @Test
    void disabledScoringResetsScore() {
        Discovery discovery = new Discovery();
        discovery.evidence.add("CROP_FARM");
        ConfigManager.get().suspicionScoring = false;

        SuspicionEngine.rescore(discovery);

        assertEquals(0, discovery.score);
        assertEquals("LOW", discovery.confidence);
    }

    @Test
    void scoreIsCappedAtOneHundred() {
        Discovery discovery = new Discovery();
        for (SuspicionEngine.Observation observation : SuspicionEngine.Observation.values()) {
            if (observation != SuspicionEngine.Observation.REPEATED_OBSERVATION) {
                discovery.evidence.add(observation.name());
                discovery.evidence.add(observation.name());
            }
        }

        ConfigManager.get().weights.replaceAll((key, value) -> 100);
        SuspicionEngine.rescore(discovery);

        assertEquals(100, discovery.score);
        assertEquals("VERY_HIGH", discovery.confidence);
    }
}
