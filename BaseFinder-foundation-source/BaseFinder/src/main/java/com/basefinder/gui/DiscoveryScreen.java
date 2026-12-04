package com.basefinder.gui;

import com.basefinder.config.ConfigManager;
import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;

import java.util.Comparator;
import java.util.List;

public final class DiscoveryScreen extends Screen {
    private final Screen parent;
    private String selectedId;
    private TextFieldWidget notes;

    public DiscoveryScreen(Screen parent) {
        super(Text.literal("BaseFinder Discoveries"));
        this.parent = parent;
    }

    private List<Discovery> visibleDiscoveries() {
        return DiscoveryManager.all().stream()
                .sorted(Comparator.comparingInt((Discovery d) -> d.score).reversed()
                        .thenComparingLong(d -> -d.discoveredAt))
                .limit(8).toList();
    }

    private Discovery selected() {
        if (selectedId == null) return null;
        return DiscoveryManager.all().stream().filter(d -> d.id.equals(selectedId)).findFirst().orElse(null);
    }

    @Override
    protected void init() {
        int left = width / 2 - 205;
        int y = 55;
        for (Discovery d : visibleDiscoveries()) {
            String label = String.format("%s  %d/100  %s  [%d %d %d]",
                    d.id, d.score, d.confidence, d.x, d.y, d.z);
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                selectedId = d.id;
                clearAndInit();
            }).dimensions(left, y, 410, 20).build());
            y += 24;
        }

        Discovery d = selected();
        int actionY = Math.max(y + 4, 270);
        addDrawableChild(ButtonWidget.builder(Text.literal("Cycle status"), b -> {
            Discovery current = selected();
            if (current != null) {
                Discovery.Status[] values = Discovery.Status.values();
                current.status = values[(current.status.ordinal() + 1) % values.length];
                DiscoveryManager.save();
                clearAndInit();
            }
        }).dimensions(left, actionY, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete selected"), b -> {
            if (selectedId != null) {
                DiscoveryManager.delete(selectedId);
                selectedId = null;
                clearAndInit();
            }
        }).dimensions(left + 140, actionY, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Capture evidence"), b -> captureEvidence())
                .dimensions(left + 280, actionY, 130, 20).build());

        notes = new TextFieldWidget(textRenderer, left, actionY + 28, 410, 20, Text.literal("Discovery notes"));
        notes.setMaxLength(500);
        if (d != null) notes.setText(d.notes == null ? "" : d.notes);
        addDrawableChild(notes);
        addDrawableChild(ButtonWidget.builder(Text.literal("Save notes"), b -> {
            Discovery current = selected();
            if (current != null) {
                current.notes = notes.getText();
                DiscoveryManager.save();
            }
        }).dimensions(left, actionY + 54, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Refresh"), b -> clearAndInit())
                .dimensions(left + 140, actionY + 54, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(left + 280, actionY + 54, 130, 20).build());
    }

    private void captureEvidence() {
        Discovery d = selected();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (d == null || mc.player == null) return;
        if (!ConfigManager.get().evidenceCamera) {
            mc.player.sendMessage(Text.literal("BaseFinder: evidence screenshots are disabled in settings."), true);
            return;
        }
        ScreenshotRecorder.saveScreenshot(mc.runDirectory, mc.getFramebuffer(), message -> {
            d.screenshot = message.getString();
            DiscoveryManager.save();
            if (mc.player != null) mc.player.sendMessage(Text.literal("BaseFinder: screenshot captured and linked to discovery " + d.id), true);
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        Discovery d = selected();
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(d == null ? "Select a discovery above to manage it." :
                        "Selected: " + d.id + " | " + d.status + " | evidence " + d.evidence.size()
                                + " | " + d.dimension + (d.linkedPortalId.isBlank() ? "" : " | paired portal: " + d.linkedPortalId)
                                + (d.screenshot.isBlank() ? "" : " | screenshot saved")),
                width / 2, 38, 0xBBBBBB);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
