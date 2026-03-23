package com.gabeshackmod.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minimal GameRenderer mixin — kept as a registered mixin target.
 * Actual HUD/overlay rendering is done in MixinClientPlayer (Gui mixin)
 * and ESPRenderer (WorldRenderEvents callback).
 */
@Environment(EnvType.CLIENT)
@Mixin(GameRenderer.class)
public abstract class MixinGameRenderer {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(net.minecraft.client.DeltaTracker deltaTracker,
                              boolean renderLevel, CallbackInfo ci) {
        // Reserved for future per-frame setup if needed.
    }
}
