package com.basefinder.gui;

import com.basefinder.config.BaseFinderConfig;
import com.basefinder.config.ConfigManager;
import com.basefinder.controls.MasterToggle;
import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Comparator;
import java.util.List;

public final class BaseFinderHud {
    private BaseFinderHud() {}

    public static void register() {
        HudElementRegistry.addLast(Identifier.of("basefinder", "radar"), (context, tickCounter) -> render(context));
    }

    private static void render(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        EvidenceCapture.capturePending(mc);
        BaseFinderConfig config = ConfigManager.get();
        if (!MasterToggle.isActive() || !config.hudVisible || !config.radar || mc.player == null || mc.world == null) return;

        String dimension = mc.world.getRegistryKey().getValue().toString();
        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();
        List<Discovery> nearby = DiscoveryManager.all().stream()
                .filter(d -> d.dimension.equals(dimension) && d.status != Discovery.Status.DISMISSED)
                .sorted(Comparator.comparingDouble(d -> horizontalDistanceSq(d, px, pz)))
                .limit(4).toList();
        if (nearby.isEmpty()) return;

        int x = 8;
        int y = 8;
        int width = 190;
        int height = 18 + nearby.size() * 13;
        context.fill(x - 3, y - 3, x + width, y + height, 0x99000000);
        context.drawTextWithShadow(mc.textRenderer, Text.literal("BaseFinder radar"), x, y, 0x55FFFF);
        int row = 0;
        for (Discovery d : nearby) {
            double dx = d.x - px;
            double dz = d.z - pz;
            double distance = Math.sqrt(dx * dx + dz * dz);
            double bearing = Math.toDegrees(Math.atan2(dx, dz));
            double relative = normalizeAngle(bearing + mc.player.getYaw());
            String direction = direction(relative);
            String label = String.format("%s %s %.0fm  %d/100", direction, d.id, distance, d.score);
            int color = d.score >= 75 ? 0xFFFF5555 : d.score >= 50 ? 0xFFFFAA33 : 0xFFFFFFFF;
            context.drawTextWithShadow(mc.textRenderer, Text.literal(label), x, y + 14 + row * 13, color);
            row++;
        }
    }

    private static double horizontalDistanceSq(Discovery d, double x, double z) {
        double dx = d.x - x;
        double dz = d.z - z;
        return dx * dx + dz * dz;
    }

    private static double normalizeAngle(double angle) {
        angle %= 360.0;
        if (angle > 180) angle -= 360;
        if (angle < -180) angle += 360;
        return angle;
    }

    private static String direction(double angle) {
        if (angle >= -22.5 && angle < 22.5) return "↑";
        if (angle >= 22.5 && angle < 67.5) return "↗";
        if (angle >= 67.5 && angle < 112.5) return "→";
        if (angle >= 112.5 && angle < 157.5) return "↘";
        if (angle >= 157.5 || angle < -157.5) return "↓";
        if (angle >= -157.5 && angle < -112.5) return "↙";
        if (angle >= -112.5 && angle < -67.5) return "←";
        return "↖";
    }
}
