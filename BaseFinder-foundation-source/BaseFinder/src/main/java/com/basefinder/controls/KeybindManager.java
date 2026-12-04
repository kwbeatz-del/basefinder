package com.basefinder.controls;

import com.basefinder.config.BaseFinderConfig;
import com.basefinder.gui.DiscoveryScreen;
import com.basefinder.gui.SettingsScreen;
import com.basefinder.gui.SeedCandidateScreen;
import com.basefinder.config.ConfigManager;
import com.basefinder.database.Discovery;
import com.basefinder.database.DiscoveryManager;
import com.basefinder.notifications.DiscoveryNotifier;
import com.basefinder.notifications.SoundManager;
import com.basefinder.scanner.SuspicionEngine;
import com.basefinder.scanner.ClientChunkScanner;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** All hotkeys are native Minecraft keybindings, so they appear in Options > Controls and are rebindable. */
public final class KeybindManager {
    private static KeyBinding shutdown, resume, toggleHud, openMenu, saveLocation, openDatabase, testSound, openSeedCandidates;

    private KeybindManager() {}

    public static void register() {
        // NOTE: The keybinding Category API changed in 1.21.9+. If this line fails to compile, send me the error.
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("basefinder", "main"));

        shutdown     = reg("key.basefinder.shutdown",      GLFW.GLFW_KEY_F8, category);
        resume       = reg("key.basefinder.resume",        GLFW.GLFW_KEY_F9, category);
        toggleHud    = reg("key.basefinder.toggle_hud",    GLFW.GLFW_KEY_F10, category);
        openMenu     = reg("key.basefinder.open_menu",     GLFW.GLFW_KEY_RIGHT_BRACKET, category);
        saveLocation = reg("key.basefinder.save_location", GLFW.GLFW_KEY_K, category);
        openDatabase = reg("key.basefinder.open_database", GLFW.GLFW_KEY_J, category);
        testSound    = reg("key.basefinder.test_sound",    GLFW.GLFW_KEY_UNKNOWN, category);
        openSeedCandidates = reg("key.basefinder.seed_candidates", GLFW.GLFW_KEY_U, category);

        ClientTickEvents.END_CLIENT_TICK.register(KeybindManager::onTick);
    }

    private static KeyBinding reg(String key, int code, KeyBinding.Category cat) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(key, InputUtil.Type.KEYSYM, code, cat));
    }

    private static void onTick(MinecraftClient mc) {
        // Shutdown / resume are polled even while shut down, so resume always works.
        while (shutdown.wasPressed()) {
            MasterToggle.shutdown();
            msg(mc, "BaseFinder: SHUTDOWN (resume key to restart)");
        }
        while (resume.wasPressed()) {
            MasterToggle.resume();
            ClientChunkScanner.refreshLoadedChunks();
            msg(mc, "BaseFinder: resumed");
        }
        if (!MasterToggle.isActive() || mc.currentScreen != null) {
            while (toggleHud.wasPressed() || openMenu.wasPressed() || saveLocation.wasPressed()
                    || openDatabase.wasPressed() || testSound.wasPressed() || openSeedCandidates.wasPressed()) { /* discard while inactive or a screen is open */ }
            return;
        }

        BaseFinderConfig cfg = ConfigManager.get();
        while (toggleHud.wasPressed()) {
            cfg.hudVisible = !cfg.hudVisible;
            ConfigManager.save();
            msg(mc, "BaseFinder HUD: " + (cfg.hudVisible ? "on" : "off"));
        }
        while (openMenu.wasPressed()) mc.setScreen(new SettingsScreen(mc.currentScreen));
        while (openDatabase.wasPressed()) mc.setScreen(new DiscoveryScreen(mc.currentScreen));
        while (testSound.wasPressed()) SoundManager.playTest();
        while (openSeedCandidates.wasPressed()) mc.setScreen(new SeedCandidateScreen(mc.currentScreen));
        while (saveLocation.wasPressed()) saveCurrentLocation(mc);
    }

    /** Manual save: records a discovery at the player's position and runs the alert logic. */
    private static void saveCurrentLocation(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        var pos = mc.player.getBlockPos();
        String dim = mc.world.getRegistryKey().getValue().toString();
        Discovery d = DiscoveryManager.findOrCreate(pos.getX(), pos.getY(), pos.getZ(), dim);
        if (!d.evidence.contains("MANUAL_SAVE")) d.evidence.add("MANUAL_SAVE");
        SuspicionEngine.rescore(d);
        DiscoveryManager.save();
        msg(mc, "Saved " + d.id + " at " + d.x + " " + d.y + " " + d.z + " (score " + d.score + ")");
        DiscoveryNotifier.evaluate(d);
    }

    private static void msg(MinecraftClient mc, String text) {
        if (mc.player != null) mc.player.sendMessage(Text.literal(text), true);
    }
}
