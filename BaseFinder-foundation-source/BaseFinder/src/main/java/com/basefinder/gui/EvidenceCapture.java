package com.basefinder.gui;

import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;

/** Captures on the next world HUD render, after the discovery screen has closed. */
public final class EvidenceCapture {
    private static Discovery pending;

    private EvidenceCapture() {}

    public static void request(Discovery discovery) {
        pending = discovery;
    }

    public static void capturePending(MinecraftClient client) {
        Discovery discovery = pending;
        if (discovery == null || client.player == null || client.world == null) return;
        pending = null;
        ScreenshotRecorder.saveScreenshot(client.runDirectory, client.getFramebuffer(), message -> {
            discovery.screenshot = message.getString();
            DiscoveryManager.save();
            if (client.player != null) {
                client.player.sendMessage(Text.literal("BaseFinder: screenshot captured and linked to discovery " + discovery.id), true);
            }
        });
    }
}
