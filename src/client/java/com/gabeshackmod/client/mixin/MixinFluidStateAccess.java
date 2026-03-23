package com.gabeshackmod.client.mixin;

import com.gabeshackmod.client.ModConfig;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Jesus: makes the player walk on water/lava by reporting zero fluid height,
 * so the player's feet don't sink below the fluid surface.
 */
@Mixin(FluidState.class)
public abstract class MixinFluidStateAccess {

    @Inject(method = "getHeight", at = @At("HEAD"), cancellable = true)
    private void onGetHeight(CallbackInfoReturnable<Float> cir) {
        if (!ModConfig.jesus) return;
        FluidState self = (FluidState)(Object) this;
        if (!self.isEmpty()) {
            cir.setReturnValue(0.0f);
        }
    }
}
