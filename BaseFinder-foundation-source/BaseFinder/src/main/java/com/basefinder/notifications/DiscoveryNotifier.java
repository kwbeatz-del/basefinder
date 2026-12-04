package com.basefinder.notifications;

import com.basefinder.config.BaseFinderConfig;
import com.basefinder.config.ConfigManager;
import com.basefinder.controls.MasterToggle;
import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Alert rules: fire once when score reaches the configured threshold; fire again only on
 * escalation to the very-high tier (if enabled). Cooldown is global and state is persisted.
 */
public final class DiscoveryNotifier {
    private static long lastAnyAlertAt = 0L;

    private DiscoveryNotifier() {}

    public static void evaluate(Discovery d) {
        BaseFinderConfig c = ConfigManager.get();
        if (!MasterToggle.isActive() || (!c.soundNotifications && !c.visualAlert)) return;

        int level = d.score >= c.veryHighScore ? 2 : (d.score >= c.soundMinScore ? 1 : 0);
        if (level == 0 || level <= d.notifiedLevel) return;
        if (d.notifiedLevel > 0 && !c.notifyOnEscalation) return;

        long now = System.currentTimeMillis();
        if (now - lastAnyAlertAt < c.cooldownSeconds * 1000L) return;

        lastAnyAlertAt = now;
        d.notifiedLevel = level;
        d.lastNotifiedAt = now;
        DiscoveryManager.save();

        if (c.soundNotifications) SoundManager.play(level == 2);
        if (c.visualAlert) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("BaseFinder: " + d.confidence + " (" + d.score + "/100) at "
                        + d.x + " " + d.y + " " + d.z + " [" + d.id + "]"), true);
            }
        }
    }
}
