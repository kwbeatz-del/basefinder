package com.basefinder.controls;

import com.basefinder.notifications.SoundManager;

/**
 * Master state. F8 -> shutdown(), F9 -> resume(). Neither touches saved settings or discoveries:
 * the master flag is separate from per-feature switches, so every feature keeps its own setting
 * and "restoring the previous configuration" is just flipping this flag back.
 */
public final class MasterToggle {
    private static volatile boolean active = true;

    private MasterToggle() {}

    public static boolean isActive() { return active; }

    public static void shutdown() {
        if (!active) return;
        active = false;
        SoundManager.stopAll();
    }

    public static void resume() {
        active = true;
    }
}
