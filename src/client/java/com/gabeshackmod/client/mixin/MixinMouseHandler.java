package com.gabeshackmod.client.mixin;

import com.gabeshackmod.client.ModConfig;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Freelook: locks the player's body/head rotation while still letting the
 * camera yaw/pitch move freely with the mouse.
 *
 * In Mojang mappings the mouse-look method in MouseHandler is "turnPlayer".
 * We inject AFTER it runs, then restore the body yaw so the body stays still
 * while the camera rotates.
 */
@Mixin(MouseHandler.class)
public abstract class MixinMouseHandler {

    @Shadow @Final private Minecraft minecraft;

    private static float savedYaw   = 0f;
    private static float savedPitch = 0f;
    private static boolean wasFreelook = false;

    @Inject(method = "turnPlayer", at = @At("TAIL"))
    private void onTurnPlayer(double dx, double dy, CallbackInfo ci) {
        if (!ModConfig.freelook) {
            wasFreelook = false;
            return;
        }

        if (minecraft.player == null) return;

        if (!wasFreelook) {
            // Snapshot body orientation when freelook is first activated
            savedYaw    = minecraft.player.yBodyRot;
            savedPitch  = minecraft.player.getXRot();
            wasFreelook = true;
        }

        // Re-lock body and head to the saved yaw so the body doesn't turn
        minecraft.player.yBodyRot = savedYaw;
        minecraft.player.yHeadRot = savedYaw;
    }
}
