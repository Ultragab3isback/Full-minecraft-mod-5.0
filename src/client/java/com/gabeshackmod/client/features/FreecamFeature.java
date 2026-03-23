package com.gabeshackmod.client.features;

import com.gabeshackmod.client.ModConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

@Environment(EnvType.CLIENT)
public class FreecamFeature {

    private static boolean wasActive = false;

    // Saved position when freecam was activated
    public static double savedX, savedY, savedZ;
    public static float  savedYaw, savedPitch;

    /** True while freecam is active — used by mixin to allow no-clip movement */
    public static boolean isFreecamActive() {
        return ModConfig.freecam;
    }

    public static void tick(Minecraft client) {
        boolean active = ModConfig.freecam;

        if (active && !wasActive) {
            // Freecam just turned ON — save position
            if (client.player != null) {
                savedX     = client.player.getX();
                savedY     = client.player.getY();
                savedZ     = client.player.getZ();
                savedYaw   = client.player.getYRot();
                savedPitch = client.player.getXRot();
            }
        } else if (!active && wasActive) {
            // Freecam just turned OFF — restore position
            if (client.player != null) {
                client.player.setPos(savedX, savedY, savedZ);
                client.player.setYRot(savedYaw);
                client.player.setXRot(savedPitch);
            }
        }

        wasActive = active;
    }
}
