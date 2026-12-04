package com.basefinder.notifications;

import com.basefinder.config.BaseFinderConfig;
import com.basefinder.config.ConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class SoundManager {
    public static final SoundEvent ALERT_HIGH = SoundEvent.of(Identifier.of("basefinder", "alert_high"));
    public static final SoundEvent ALERT_VERY_HIGH = SoundEvent.of(Identifier.of("basefinder", "alert_very_high"));

    private static SoundInstance current;

    private SoundManager() {}

    public static void registerSounds() {
        Registry.register(Registries.SOUND_EVENT, Identifier.of("basefinder", "alert_high"), ALERT_HIGH);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("basefinder", "alert_very_high"), ALERT_VERY_HIGH);
    }

    /** Resolved at play time so config changes apply immediately, no restart. */
    private static SoundEvent resolve(String choice) {
        return switch (choice == null ? "" : choice) {
            case "BASEFINDER_DOUBLE" -> ALERT_VERY_HIGH;
            case "VANILLA_XP" -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            default -> ALERT_HIGH;
        };
    }

    public static void play(boolean veryHigh) {
        BaseFinderConfig c = ConfigManager.get();
        if (!c.soundNotifications) return;
        playEvent(resolve(veryHigh ? c.veryHighSound : c.highSound));
    }

    public static void playTest() { playEvent(resolve(ConfigManager.get().highSound)); }

    private static void playEvent(SoundEvent event) {
        float vol = Math.max(0f, Math.min(1f, ConfigManager.get().soundVolume));
        if (vol <= 0f) return;
        stopAll();
        // Yarn 1.21.11+build.4 exposes ui(SoundEvent, pitch, volume); master(...) is absent.
        current = PositionedSoundInstance.ui(event, 1.0f, vol);
        MinecraftClient.getInstance().getSoundManager().play(current);
    }

    public static void stopAll() {
        if (current != null) {
            MinecraftClient.getInstance().getSoundManager().stop(current);
            current = null;
        }
    }
}
