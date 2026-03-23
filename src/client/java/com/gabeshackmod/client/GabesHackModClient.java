package com.gabeshackmod.client;

import com.gabeshackmod.client.features.AutoClickerFeature;
import com.gabeshackmod.client.features.ESPRenderer;
import com.gabeshackmod.client.features.FreecamFeature;
import com.gabeshackmod.client.features.ItemDuplicatorFeature;
import com.gabeshackmod.client.gui.HackMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;

@Environment(EnvType.CLIENT)
public class GabesHackModClient implements ClientModInitializer {

    public static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        // ── Keybinding: G opens the hack menu ──────────────────────────────
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.gabeshackmod.openmenu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_G,
                "key.categories.misc"
        ));

        // ── Register world-render ESP event ────────────────────────────────
        ESPRenderer.register();

        // ── Client tick loop ───────────────────────────────────────────────
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Open/close menu
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new HackMenuScreen());
                }
            }

            // Feature ticks
            AutoClickerFeature.tick(client);
            FreecamFeature.tick(client);
            ItemDuplicatorFeature.tick(client);
        });
    }
}
