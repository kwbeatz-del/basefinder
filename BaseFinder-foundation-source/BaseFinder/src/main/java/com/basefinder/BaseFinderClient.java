package com.basefinder;

import com.basefinder.config.ConfigManager;
import com.basefinder.gui.BaseFinderHud;
import com.basefinder.controls.KeybindManager;
import com.basefinder.database.DiscoveryManager;
import com.basefinder.notifications.SoundManager;
import com.basefinder.scanner.ClientChunkScanner;
import net.fabricmc.api.ClientModInitializer;

public class BaseFinderClient implements ClientModInitializer {
    public static final String MOD_ID = "basefinder";

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        DiscoveryManager.load();
        SoundManager.registerSounds();
        ClientChunkScanner.register();
        BaseFinderHud.register();
        KeybindManager.register();
    }
}
