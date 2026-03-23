package com.gabeshackmod.client.mixin;

import com.gabeshackmod.client.ModConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    /**
     * Intercept incoming damage for the local player only.
     * - Invincibility ON  → cancel ALL damage.
     * - No-Fall-Damage ON → cancel fall / fly-into-wall damage only.
     */
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void onHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity)(Object) this;

        if (!(self instanceof Player)) return;

        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || !self.getUUID().equals(mc.player.getUUID())) return;

        if (ModConfig.invincibility) {
            cir.setReturnValue(false);
            return;
        }

        if (ModConfig.noFallDamage) {
            if (source.is(DamageTypes.FALL) || source.is(DamageTypes.FLY_INTO_WALL)) {
                cir.setReturnValue(false);
            }
        }
    }
}
