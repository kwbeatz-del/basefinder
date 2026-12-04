package com.basefinder.gui;

import com.basefinder.config.BaseFinderConfig;
import com.basefinder.config.ConfigManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class SeedCandidateScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget seedInput;
    private String status = "Candidates are stored locally; remote-world seed verification is not available.";

    public SeedCandidateScreen(Screen parent) {
        super(Text.literal("BaseFinder Seed Candidates"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 180;
        seedInput = new TextFieldWidget(textRenderer, left, 58, 250, 20, Text.literal("64-bit seed"));
        seedInput.setMaxLength(20);
        seedInput.setTextPredicate(value -> value.isEmpty() || value.matches("-?\\d{0,19}"));
        addDrawableChild(seedInput);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add candidate"), b -> addCandidate())
                .dimensions(left + 260, 58, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Open SeedCrackerX"), b -> openSeedCracker())
                .dimensions(left, 82, 360, 20).build());

        List<Long> candidates = new ArrayList<>(ConfigManager.get().seedCandidates);
        int y = 92;
        for (Long candidate : candidates.subList(0, Math.min(10, candidates.size()))) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Remove " + candidate), b -> {
                ConfigManager.get().seedCandidates.remove(candidate);
                ConfigManager.save();
                status = "Removed candidate " + candidate;
                clearAndInit();
            }).dimensions(left, y, 360, 20).build());
            y += 24;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(width / 2 - 100, height - 32, 200, 20).build());
    }

    private void openSeedCracker() {
        if (!FabricLoader.getInstance().isModLoaded("seedcrackerx")) {
            status = "SeedCrackerX is not installed. Install the official 1.21.11 build alongside BaseFinder.";
            return;
        }
        if (client != null) client.setScreen(new ChatScreen("/seedcracker gui", true));
    }

    private void addCandidate() {
        try {
            long seed = Long.parseLong(seedInput.getText().trim());
            BaseFinderConfig config = ConfigManager.get();
            if (!config.seedAnalysis) {
                status = "Enable candidate seed analysis in Settings first.";
                return;
            }
            if (!config.seedCandidates.contains(seed)) {
                if (config.seedCandidates.size() >= 1000) {
                    status = "Candidate list is full (1000 maximum).";
                    return;
                }
                config.seedCandidates.add(seed);
                ConfigManager.save();
            }
            status = "Stored candidate " + seed + ". It has not been validated against this server.";
            seedInput.setText("");
            clearAndInit();
        } catch (NumberFormatException e) {
            status = "Enter a valid signed 64-bit integer.";
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid a second blur pass; Minecraft manages screen background blur per frame.
        context.fill(0, 0, width, height, 0xC0101010);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, 40, 0xFFCC55);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Saved candidates: " + ConfigManager.get().seedCandidates.size()
                        + " | " + (FabricLoader.getInstance().isModLoaded("seedcrackerx") ? "SeedCrackerX detected." : "SeedCrackerX not detected.")),
                width / 2, height - 52, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (client != null) client.setScreen(parent);
    }
}
