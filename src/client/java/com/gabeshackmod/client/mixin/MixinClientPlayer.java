package com.gabeshackmod.client.mixin;

import com.gabeshackmod.client.ModConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Gui.class)
public abstract class MixinClientPlayer {

    /**
     * Inject after the vanilla HUD renders to draw our custom overlays.
     */
    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(GuiGraphics gfx, DeltaTracker delta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (mc.options.hideGui) return;

        int screenW = gfx.guiWidth();
        int screenH = gfx.guiHeight();

        if (ModConfig.armorHUD) {
            renderArmorHUD(gfx, mc, screenW, screenH);
        }

        if (ModConfig.healthIndicators) {
            renderHealthIndicators(gfx, mc, screenW, screenH);
        }

        if (ModConfig.playerESP) {
            renderPlayerESPNameTags(gfx, mc, screenW, screenH);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Armor HUD — shows each armor piece's durability bar next to the HUD
    // Inspired by Uku's Armor HUD: bottom-left, stacked vertically
    // ─────────────────────────────────────────────────────────────────────────
    private void renderArmorHUD(GuiGraphics gfx, Minecraft mc, int sw, int sh) {
        Player player = mc.player;

        // Hotbar sits at sh - 22 in vanilla; place armor HUD just above it
        int baseY = sh - 24;
        int baseX = 2;

        // Render order: boots(0), leggings(1), chestplate(2), helmet(3)
        // Draw from bottom up so boots are nearest the hotbar
        for (int i = 0; i < 4; i++) {
            ItemStack stack = player.getInventory().armor.get(i);
            if (stack.isEmpty()) continue;

            int y = baseY - i * 13;

            // Background pill
            gfx.fill(baseX, y, baseX + 80, y + 11, 0xAA000000);

            // Armor piece name (trimmed)
            String name = stack.getHoverName().getString();
            if (name.length() > 9) name = name.substring(0, 9);

            // Color by tier keyword
            int nameColor = 0xFFCCCCCC;
            String nameLower = name.toLowerCase();
            if (nameLower.contains("nether") || nameLower.contains("iron"))   nameColor = 0xFFAAAAAA;
            if (nameLower.contains("gold") || nameLower.contains("chain"))    nameColor = 0xFFFFDD44;
            if (nameLower.contains("diamond"))                                  nameColor = 0xFF44EEFF;
            if (nameLower.contains("netherite"))                                nameColor = 0xFFAA88CC;

            gfx.drawString(mc.font, name, baseX + 2, y + 2, nameColor, false);

            // Durability bar (right side of label)
            if (stack.isDamageableItem()) {
                int maxDur = stack.getMaxDamage();
                int curDur = maxDur - stack.getDamageValue();
                float frac = (float) curDur / maxDur;

                int barX = baseX + 55;
                int barW = 22;
                // Track
                gfx.fill(barX, y + 3, barX + barW, y + 8, 0xFF333333);
                // Fill
                int fillColor;
                if      (frac > 0.66f) fillColor = 0xFF44FF44;
                else if (frac > 0.33f) fillColor = 0xFFFFAA00;
                else                   fillColor = 0xFFFF3333;
                gfx.fill(barX, y + 3, barX + (int)(barW * frac), y + 8, fillColor);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Health Indicators — projected HP text above each nearby living entity
    // ─────────────────────────────────────────────────────────────────────────
    private void renderHealthIndicators(GuiGraphics gfx, Minecraft mc, int sw, int sh) {
        if (mc.level == null) return;

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living)) continue;
            if (entity == mc.player) continue;
            if (entity.isInvisible()) continue;

            double[] screen = worldToScreen(mc, entity.getX(),
                    entity.getY() + entity.getBbHeight() + 0.25, entity.getZ());
            if (screen == null) continue;

            int sx = (int) screen[0];
            int sy = (int) screen[1];

            float hp    = living.getHealth();
            float maxHp = living.getMaxHealth();
            String hpStr = String.format("%.0f/%.0f", hp, maxHp);
            int textW = mc.font.width(hpStr);

            float frac = hp / maxHp;
            int color = frac > 0.5f ? 0xFF44FF44 : (frac > 0.25f ? 0xFFFFAA00 : 0xFFFF3333);

            gfx.fill(sx - textW / 2 - 1, sy - 1, sx + textW / 2 + 1, sy + 9, 0x88000000);
            gfx.drawString(mc.font, hpStr, sx - textW / 2, sy, color, false);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Player ESP name tags — always-visible player names through walls
    // ─────────────────────────────────────────────────────────────────────────
    private void renderPlayerESPNameTags(GuiGraphics gfx, Minecraft mc, int sw, int sh) {
        if (mc.level == null) return;

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Player player)) continue;
            if (entity == mc.player) continue;

            double[] screen = worldToScreen(mc, entity.getX(),
                    entity.getY() + entity.getBbHeight() + 0.4, entity.getZ());
            if (screen == null) continue;

            int sx = (int) screen[0];
            int sy = (int) screen[1];

            // Name tag
            String name = player.getName().getString();
            int textW = mc.font.width(name);
            gfx.fill(sx - textW / 2 - 2, sy - 2, sx + textW / 2 + 2, sy + 10, 0xAA000000);
            gfx.drawString(mc.font, name, sx - textW / 2, sy, 0xFF00C8FF, false);

            // HP line below name (only if healthIndicators is NOT also on, to avoid double-render)
            if (!ModConfig.healthIndicators) {
                float hp    = player.getHealth();
                float maxHp = player.getMaxHealth();
                String hpStr = String.format("%.0fHP", hp);
                int hpW = mc.font.width(hpStr);
                float frac = hp / maxHp;
                int hpColor = frac > 0.5f ? 0xFF44FF44 : (frac > 0.25f ? 0xFFFFAA00 : 0xFFFF3333);
                gfx.drawString(mc.font, hpStr, sx - hpW / 2, sy + 10, hpColor, false);
            }
        }
    }

    /**
     * Projects a world-space point to 2D screen coordinates.
     * Uses camera yaw/pitch + FOV math.
     * Returns null if the point is behind the camera or off-screen.
     */
    private double[] worldToScreen(Minecraft mc, double wx, double wy, double wz) {
        net.minecraft.world.phys.Vec3 camPos = mc.gameRenderer.getMainCamera().getPosition();

        double dx = wx - camPos.x;
        double dy = wy - camPos.y;
        double dz = wz - camPos.z;

        float yaw   = mc.gameRenderer.getMainCamera().getYRot();
        float pitch = mc.gameRenderer.getMainCamera().getXRot();

        double yawRad   = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);

        double cosYaw   = Math.cos(yawRad);
        double sinYaw   = Math.sin(yawRad);
        double cosPitch = Math.cos(pitchRad);
        double sinPitch = Math.sin(pitchRad);

        // Forward vector
        double fwdX = -sinYaw * cosPitch;
        double fwdY = -sinPitch;
        double fwdZ =  cosYaw * cosPitch;

        // Dot with forward to get depth
        double depth = dx * fwdX + dy * fwdY + dz * fwdZ;
        if (depth <= 0.1) return null;

        // Right vector
        double rightX =  cosYaw;
        double rightZ =  sinYaw;

        // Up vector
        double upX =  sinYaw * sinPitch;
        double upY =  cosPitch;
        double upZ = -cosYaw * sinPitch;

        double camX = (dx * rightX + dz * rightZ) / depth;
        double camY = -(dx * upX + dy * upY + dz * upZ) / depth;

        // FOV in radians
        double fovRad = Math.toRadians(mc.options.fov().get());
        double fovFactor = 1.0 / Math.tan(fovRad / 2.0);

        int guiW = mc.getWindow().getGuiScaledWidth();
        int guiH = mc.getWindow().getGuiScaledHeight();

        double px = (camX * fovFactor * ((double) guiH / guiW) + 1.0) * guiW / 2.0;
        double py = (camY * fovFactor + 1.0) * guiH / 2.0;

        // Cull if wildly off-screen
        if (px < -500 || px > guiW + 500 || py < -500 || py > guiH + 500) return null;

        return new double[]{ px, py };
    }
}
