package com.basefinder.gui;

import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;

/** Captures on the next world HUD render, after the discovery screen has closed. */
public final class EvidenceCapture {
    private static Discovery pending;
    private static ClientWorld pendingWorld;

    private EvidenceCapture() {}

    public static void request(Discovery discovery, ClientWorld world) {
        pending = discovery;
        pendingWorld = world;
    }

    public static void capturePending(MinecraftClient client) {
        Discovery discovery = pending;
        if (discovery == null) return;
        if (client.world == null) return;
        if (client.world != pendingWorld) {
            pending = null;
            pendingWorld = null;
            return;
        }
        if (client.player == null) return;
        pending = null;
        pendingWorld = null;
        ScreenshotRecorder.saveScreenshot(client.runDirectory, client.getFramebuffer(), message -> client.execute(() -> {
            discovery.screenshot = message.getString();
            DiscoveryManager.save();
            if (client.player != null) {
                client.player.sendMessage(Text.literal("BaseFinder screenshot result for " + discovery.id + ": " + message.getString()), true);
            }
        }));
    }
}
