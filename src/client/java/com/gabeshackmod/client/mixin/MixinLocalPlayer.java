package com.gabeshackmod.client.mixin;

import com.gabeshackmod.client.ModConfig;
import com.gabeshackmod.client.features.FreecamFeature;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public abstract class MixinLocalPlayer {

    private static final ResourceLocation SPEED_MOD_ID =
            ResourceLocation.fromNamespaceAndPath("gabeshackmod", "speed_boost");
    private static final ResourceLocation REACH_MOD_ID =
            ResourceLocation.fromNamespaceAndPath("gabeshackmod", "reach_boost");
    private static final ResourceLocation DAMAGE_MOD_ID =
            ResourceLocation.fromNamespaceAndPath("gabeshackmod", "damage_boost");

    /**
     * Called every tick for the local player.
     * We apply/remove attribute modifiers here for speed, reach, and damage.
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer)(Object) this;

        // ── Speed ──────────────────────────────────────────────────────────
        AttributeInstance speedAttr = self.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(SPEED_MOD_ID);
            if (ModConfig.extraSpeed) {
                // Default walking speed is 0.1; we set movement speed to multiplier * default
                double bonus = (ModConfig.speedMultiplier - 1.0) * 0.1;
                speedAttr.addTransientModifier(new AttributeModifier(
                        SPEED_MOD_ID,
                        bonus,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }

        // ── Extra Reach ────────────────────────────────────────────────────
        AttributeInstance reachAttr = self.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (reachAttr != null) {
            reachAttr.removeModifier(REACH_MOD_ID);
            if (ModConfig.extraReach) {
                reachAttr.addTransientModifier(new AttributeModifier(
                        REACH_MOD_ID,
                        ModConfig.extraReachBlocks,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }

        // ── Entity Interaction Reach ───────────────────────────────────────
        AttributeInstance entityReachAttr = self.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if (entityReachAttr != null) {
            entityReachAttr.removeModifier(REACH_MOD_ID);
            if (ModConfig.extraReach) {
                entityReachAttr.addTransientModifier(new AttributeModifier(
                        REACH_MOD_ID,
                        ModConfig.extraReachBlocks,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }

        // ── Extra Damage ───────────────────────────────────────────────────
        AttributeInstance dmgAttr = self.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.removeModifier(DAMAGE_MOD_ID);
            if (ModConfig.extraDamage) {
                // Get current base damage and add multiplier bonus
                double base = dmgAttr.getBaseValue();
                double bonus = base * (ModConfig.damageMultiplier - 1.0);
                dmgAttr.addTransientModifier(new AttributeModifier(
                        DAMAGE_MOD_ID,
                        bonus,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }

        // ── Flight ─────────────────────────────────────────────────────────
        self.getAbilities().mayfly   = ModConfig.flight || self.isCreative();
        if (!ModConfig.flight && !self.isCreative() && !self.isSpectator()) {
            if (self.getAbilities().flying) {
                self.getAbilities().flying = false;
                self.onUpdateAbilities();
            }
        } else if (ModConfig.flight) {
            self.getAbilities().mayfly = true;
        }

        // ── No Fall Damage ─────────────────────────────────────────────────
        // Handled in MixinLivingEntity

        // ── Invincibility: keep full health ───────────────────────────────
        if (ModConfig.invincibility) {
            self.setHealth(self.getMaxHealth());
            // Also suppress hurt timer
            self.hurtTime = 0;
            self.invulnerableTime = 20;
        }

        // ── Freecam: allow no-clip movement ───────────────────────────────
        if (FreecamFeature.isFreecamActive()) {
            self.noPhysics = true;
        } else {
            // Only reset if we set it
            if (self.noPhysics && !self.isSpectator()) {
                self.noPhysics = false;
            }
        }
    }

    /**
     * Jesus: prevent sinking into water/lava by treating fluid as solid.
     * We do this by injecting into the method that calculates fluid-based movement.
     */
    @Inject(method = "isUnderWater", at = @At("HEAD"), cancellable = true)
    private void onIsUnderWater(CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.jesus) {
            cir.setReturnValue(false);
        }
    }
}
