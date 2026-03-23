package com.gabeshackmod.client.features;

import com.gabeshackmod.client.ModConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

@Environment(EnvType.CLIENT)
public class AutoClickerFeature {

    private static long lastClickTime = 0;

    public static void tick(Minecraft client) {
        if (!ModConfig.autoClicker) return;
        if (client.player == null) return;
        if (client.screen != null) return; // don't click while in menus

        long nowMs = System.currentTimeMillis();
        long intervalMs = (long)(1000.0f / Math.max(1f, ModConfig.autoClickerCPS));

        if (nowMs - lastClickTime < intervalMs) return;
        lastClickTime = nowMs;

        if (client.hitResult == null) return;

        switch (client.hitResult.getType()) {
            case ENTITY -> {
                if (client.crosshairPickEntity != null) {
                    client.gameMode.attack(client.player, client.crosshairPickEntity);
                    client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                }
            }
            case BLOCK -> {
                net.minecraft.world.phys.BlockHitResult blockHit =
                        (net.minecraft.world.phys.BlockHitResult) client.hitResult;
                client.gameMode.startDestroyBlock(blockHit.getBlockPos(), blockHit.getDirection());
            }
            default -> {}
        }
    }
}
