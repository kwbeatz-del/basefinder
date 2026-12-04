package com.basefinder.gui;

import com.basefinder.config.BaseFinderConfig;
import com.basefinder.config.ConfigManager;
import com.basefinder.notifications.SoundManager;
import com.basefinder.scanner.ClientChunkScanner;
import com.basefinder.scanner.SuspicionEngine;
import com.basefinder.database.DiscoveryManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class SettingsScreen extends Screen {
    private final Screen parent;
    private final BaseFinderConfig config = ConfigManager.get();

    public SettingsScreen(Screen parent) {
        super(Text.literal("BaseFinder Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 190;
        int right = width / 2 + 10;
        int y = 48;
        addToggle(left, y, "Terrain scanner", () -> config.terrainScanner, v -> config.terrainScanner = v);
        addToggle(left, y += 25, "Structure detector", () -> config.structureDetector, v -> config.structureDetector = v);
        addToggle(left, y += 25, "Portal tracker", () -> config.portalTracker, v -> config.portalTracker = v);
        addToggle(left, y += 25, "Suspicion scoring", () -> config.suspicionScoring, v -> config.suspicionScoring = v);
        addToggle(left, y += 25, "Radar HUD", () -> config.radar, v -> config.radar = v);
        y = 48;
        addToggle(right, y, "Candidate seed notebook", () -> config.seedAnalysis, v -> config.seedAnalysis = v);
        addToggle(right, y += 25, "Evidence screenshots", () -> config.evidenceCamera, v -> config.evidenceCamera = v);
        addToggle(right, y += 25, "Persist history", () -> config.investigationHistory, v -> config.investigationHistory = v);
        addToggle(right, y += 25, "Sound notifications", () -> config.soundNotifications, v -> config.soundNotifications = v);
        addToggle(right, y += 25, "Visual alerts", () -> config.visualAlert, v -> config.visualAlert = v);

        int controlY = 190;
        addDrawableChild(ButtonWidget.builder(Text.literal("Alert threshold: " + config.soundMinScore + "  [-]"), b -> {
            config.soundMinScore = Math.max(0, config.soundMinScore - 5);
            config.sanitize(); ConfigManager.save(); clearAndInit();
        }).dimensions(left, controlY, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Alert threshold: " + config.soundMinScore + "  [+]"), b -> {
            config.soundMinScore = Math.min(100, config.soundMinScore + 5);
            config.sanitize(); ConfigManager.save(); clearAndInit();
        }).dimensions(left + 190, controlY, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Very high: " + config.veryHighScore + "  [-]"), b -> {
            config.veryHighScore = Math.max(config.soundMinScore, config.veryHighScore - 5);
            config.sanitize(); ConfigManager.save(); clearAndInit();
        }).dimensions(left, controlY + 25, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Very high: " + config.veryHighScore + "  [+]"), b -> {
            config.veryHighScore = Math.min(100, config.veryHighScore + 5);
            config.sanitize(); ConfigManager.save(); clearAndInit();
        }).dimensions(left + 190, controlY + 25, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("High sound: " + config.highSound), b -> {
            config.highSound = nextSound(config.highSound);
            ConfigManager.save(); clearAndInit();
        }).dimensions(left, controlY + 50, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Very high sound: " + config.veryHighSound), b -> {
            config.veryHighSound = nextSound(config.veryHighSound);
            ConfigManager.save(); clearAndInit();
        }).dimensions(left + 190, controlY + 50, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Volume: " + Math.round(config.soundVolume * 100) + "%  [-]"), b -> {
            config.soundVolume = Math.max(0f, config.soundVolume - 0.1f);
            ConfigManager.save(); clearAndInit();
        }).dimensions(left, controlY + 75, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Volume: " + Math.round(config.soundVolume * 100) + "%  [+]"), b -> {
            config.soundVolume = Math.min(1f, config.soundVolume + 0.1f);
            ConfigManager.save(); clearAndInit();
        }).dimensions(left + 190, controlY + 75, 185, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Test alert sound"), b -> SoundManager.playTest())
                .dimensions(left, controlY + 100, 185, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Manage seed candidates"), b -> {
            if (client != null) client.setScreen(new SeedCandidateScreen(this));
        }).dimensions(left + 190, controlY + 100, 185, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Rebind hotkeys"), b -> {
            if (client != null) client.setScreen(new ControlsOptionsScreen(this, client.options));
        }).dimensions(left, controlY + 125, 185, 20).build());

        int weightIndex = 0;
        for (String key : config.weights.keySet()) {
            final String weightKey = key;
            int wx = width / 2 - 190 + (weightIndex % 2) * 200;
            int wy = 356 + (weightIndex / 2) * 22;
            addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> {
                config.weights.put(weightKey, Math.max(0, config.weights.getOrDefault(weightKey, 0) - 1));
                ConfigManager.save(); clearAndInit();
            }).dimensions(wx + 150, wy, 20, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
                config.weights.put(weightKey, Math.min(100, config.weights.getOrDefault(weightKey, 0) + 1));
                ConfigManager.save(); clearAndInit();
            }).dimensions(wx + 172, wy, 20, 20).build());
            weightIndex++;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(width / 2 - 100, height - 32, 200, 20).build());
    }

    private void addToggle(int x, int y, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label + ": " + (getter.get() ? "ON" : "OFF")), b -> {
            setter.accept(!getter.get());
            ConfigManager.save();
            if (getter.get() && (label.equals("Terrain scanner") || label.equals("Structure detector") || label.equals("Portal tracker"))) ClientChunkScanner.refreshLoadedChunks();
            if (label.equals("Suspicion scoring")) {
                for (var discovery : DiscoveryManager.all()) SuspicionEngine.rescore(discovery);
                DiscoveryManager.save();
            }
            if (label.equals("Persist history") && getter.get()) DiscoveryManager.load();
            clearAndInit();
        }).dimensions(x, y, 185, 20).build());
    }

    private static String shortWeightName(String key) {
        return switch (key) {
            case "UNUSUAL_ARRANGEMENT" -> "Arrangement";
            case "ARTIFICIAL_LIGHTING" -> "Lighting";
            case "PLAYER_PATH" -> "Paths";
            case "CROP_FARM" -> "Crops";
            case "PORTAL_INFRASTRUCTURE" -> "Portals";
            case "MULTIPLE_BUILDINGS" -> "Structures";
            case "REPEATED_OBSERVATION" -> "Repeat";
            default -> key;
        };
    }

    private static String nextSound(String current) {
        return switch (current) {
            case "BASEFINDER_PING" -> "BASEFINDER_DOUBLE";
            case "BASEFINDER_DOUBLE" -> "VANILLA_XP";
            default -> "BASEFINDER_PING";
        };
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid a second blur pass; Minecraft manages screen background blur per frame.
        context.fill(0, 0, width, height, 0xC0101010);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Rebind all BaseFinder keys in Options > Controls > BaseFinder"),
                width / 2, 34, 0xAAAAAA);
        context.drawTextWithShadow(textRenderer, Text.literal("Scoring weights (click +/- to adjust):"), width / 2 - 190, 340, 0xFFFFFF);
        int i = 0;
        for (Map.Entry<String, Integer> entry : config.weights.entrySet()) {
            final String key = entry.getKey();
            int x = width / 2 - 190 + (i % 2) * 200;
            int y = 356 + (i / 2) * 22;
            context.drawTextWithShadow(textRenderer, Text.literal(shortWeightName(key) + ": " + entry.getValue()), x, y + 5, 0xDDDDDD);
            i++;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (client != null) client.setScreen(parent);
    }
}
