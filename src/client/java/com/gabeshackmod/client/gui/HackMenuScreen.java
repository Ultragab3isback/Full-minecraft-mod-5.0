package com.gabeshackmod.client.gui;

import com.gabeshackmod.client.ModConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class HackMenuScreen extends Screen {

    // ── Layout constants ───────────────────────────────────────────────────
    private static final int PANEL_W      = 420;
    private static final int PANEL_H      = 500;
    private static final int COLUMN_COUNT = 2;
    private static final int TOGGLE_W     = 180;
    private static final int TOGGLE_H     = 22;
    private static final int SLIDER_W     = 180;
    private static final int SLIDER_H     = 22;
    private static final int PADDING      = 12;
    private static final int ROW_GAP      = 6;

    // ── Colors ─────────────────────────────────────────────────────────────
    private static final int COLOR_BG           = 0xE8101010;
    private static final int COLOR_PANEL        = 0xFF1A1A2E;
    private static final int COLOR_HEADER       = 0xFF16213E;
    private static final int COLOR_TOGGLE_ON    = 0xFF00C896;
    private static final int COLOR_TOGGLE_OFF   = 0xFF3A3A4A;
    private static final int COLOR_TOGGLE_TEXT  = 0xFFEEEEEE;
    private static final int COLOR_TITLE        = 0xFF00C896;
    private static final int COLOR_SLIDER_BG    = 0xFF2A2A3E;
    private static final int COLOR_SLIDER_FILL  = 0xFF0080FF;
    private static final int COLOR_SLIDER_TEXT  = 0xFFCCCCCC;
    private static final int COLOR_CATEGORY     = 0xFF888899;

    // ── Widget lists ───────────────────────────────────────────────────────
    private final List<ToggleButton> toggles = new ArrayList<>();
    private final List<SliderWidget> sliders  = new ArrayList<>();

    // Scroll
    private int scrollOffset = 0;
    private static final int SCROLL_SPEED = 12;

    // Panel position (computed in init)
    private int panelX, panelY;

    public HackMenuScreen() {
        super(Component.literal("Gabe's Hack Mod"));
    }

    @Override
    protected void init() {
        super.init();
        toggles.clear();
        sliders.clear();

        panelX = (this.width  - PANEL_W) / 2;
        panelY = (this.height - PANEL_H) / 2;

        // Content area starts below header
        int contentX = panelX + PADDING;
        int contentY = panelY + 48; // below header

        // ── Build toggle list ──────────────────────────────────────────────
        addToggle("⚡ Extra Speed",       () -> ModConfig.extraSpeed,       v -> ModConfig.extraSpeed       = v);
        addToggle("✈ Flight",             () -> ModConfig.flight,            v -> ModConfig.flight            = v);
        addToggle("🛡 Invincibility",      () -> ModConfig.invincibility,    v -> ModConfig.invincibility    = v);
        addToggle("⚔ Extra Damage",       () -> ModConfig.extraDamage,      v -> ModConfig.extraDamage      = v);
        addToggle("👁 Freecam",           () -> ModConfig.freecam,          v -> ModConfig.freecam          = v);
        addToggle("🔭 Freelook",          () -> ModConfig.freelook,         v -> ModConfig.freelook         = v);
        addToggle("📦 Item Duplicator",   () -> ModConfig.itemDuplicator,   v -> ModConfig.itemDuplicator   = v);
        addToggle("🖱 Auto Clicker",      () -> ModConfig.autoClicker,      v -> ModConfig.autoClicker      = v);
        addToggle("👤 Player ESP",        () -> ModConfig.playerESP,        v -> ModConfig.playerESP        = v);
        addToggle("📫 Chest ESP",         () -> ModConfig.chestESP,         v -> ModConfig.chestESP         = v);
        addToggle("📦 Shulker ESP",       () -> ModConfig.shulkerESP,       v -> ModConfig.shulkerESP       = v);
        addToggle("🌊 Jesus",             () -> ModConfig.jesus,            v -> ModConfig.jesus            = v);
        addToggle("🍃 No Fall Damage",    () -> ModConfig.noFallDamage,     v -> ModConfig.noFallDamage     = v);
        addToggle("🎯 Extra Reach",       () -> ModConfig.extraReach,       v -> ModConfig.extraReach       = v);
        addToggle("❤ Health Indicators", () -> ModConfig.healthIndicators, v -> ModConfig.healthIndicators = v);
        addToggle("🔧 Armor HUD",         () -> ModConfig.armorHUD,         v -> ModConfig.armorHUD         = v);

        // ── Build slider list ──────────────────────────────────────────────
        addSlider("Speed Multiplier", 1.0f, 10.0f,
                () -> ModConfig.speedMultiplier,
                v -> ModConfig.speedMultiplier = v,
                "x%.1f");
        addSlider("Damage Multiplier", 1.0f, 10.0f,
                () -> ModConfig.damageMultiplier,
                v -> ModConfig.damageMultiplier = v,
                "x%.1f");
        addSlider("Auto-Clicker CPS", 1.0f, 20.0f,
                () -> ModConfig.autoClickerCPS,
                v -> ModConfig.autoClickerCPS = v,
                "%.0f CPS");
        addSlider("Extra Reach (blocks)", 0.0f, 10.0f,
                () -> ModConfig.extraReachBlocks,
                v -> ModConfig.extraReachBlocks = v,
                "+%.1f blk");

        layoutWidgets();
    }

    private void addToggle(String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        toggles.add(new ToggleButton(label, getter, setter));
    }

    private void addSlider(String label, float min, float max,
                           Supplier<Float> getter, Consumer<Float> setter, String fmt) {
        sliders.add(new SliderWidget(label, min, max, getter, setter, fmt));
    }

    /** Lay out all widgets into a 2-column grid for toggles, then sliders below */
    private void layoutWidgets() {
        int contentX = panelX + PADDING;
        int contentStartY = panelY + 48;

        int col0X = contentX;
        int col1X = contentX + TOGGLE_W + PADDING;

        int leftY  = contentStartY;
        int rightY = contentStartY;

        for (int i = 0; i < toggles.size(); i++) {
            ToggleButton t = toggles.get(i);
            if (i % 2 == 0) {
                t.x = col0X;
                t.y = leftY;
                leftY += TOGGLE_H + ROW_GAP;
            } else {
                t.x = col1X;
                t.y = rightY;
                rightY += TOGGLE_H + ROW_GAP;
            }
        }

        // Sliders go below the toggle grid
        int sliderY = Math.max(leftY, rightY) + PADDING;
        int sliderX = contentX;
        for (SliderWidget s : sliders) {
            s.x = sliderX;
            s.y = sliderY;
            sliderY += SLIDER_H + ROW_GAP + 8; // extra gap for label
        }
    }

    // ── Total scrollable height ────────────────────────────────────────────
    private int totalContentHeight() {
        if (sliders.isEmpty() && toggles.isEmpty()) return 0;
        int maxY = 0;
        for (ToggleButton t : toggles) maxY = Math.max(maxY, t.y + TOGGLE_H);
        for (SliderWidget  s : sliders) maxY = Math.max(maxY, s.y + SLIDER_H + 16);
        return maxY - (panelY + 48);
    }

    private int maxScroll() {
        int visibleH = PANEL_H - 48 - PADDING;
        return Math.max(0, totalContentHeight() - visibleH);
    }

    // ── Rendering ─────────────────────────────────────────────────────────
    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        // Dim background
        gfx.fill(0, 0, this.width, this.height, COLOR_BG);

        // Panel shadow
        gfx.fill(panelX + 4, panelY + 4, panelX + PANEL_W + 4, panelY + PANEL_H + 4, 0x55000000);

        // Panel background
        gfx.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, COLOR_PANEL);

        // Header bar
        gfx.fill(panelX, panelY, panelX + PANEL_W, panelY + 38, COLOR_HEADER);

        // Title
        String title = "⚡ Gabe's Hack Mod";
        int titleW = this.font.width(title);
        gfx.drawString(this.font, title, panelX + (PANEL_W - titleW) / 2, panelY + 13, COLOR_TITLE, false);

        // Divider line
        gfx.fill(panelX, panelY + 38, panelX + PANEL_W, panelY + 40, 0xFF00C896);

        // Clip to content area using scissor
        int clipX1 = panelX + 2;
        int clipY1 = panelY + 42;
        int clipX2 = panelX + PANEL_W - 2;
        int clipY2 = panelY + PANEL_H - 2;

        gfx.enableScissor(clipX1, clipY1, clipX2, clipY2);

        // Render toggles
        for (ToggleButton t : toggles) {
            int ry = t.y - scrollOffset;
            if (ry + TOGGLE_H < clipY1 || ry > clipY2) continue;
            boolean on = t.getter.get();
            int bgColor = on ? COLOR_TOGGLE_ON : COLOR_TOGGLE_OFF;
            gfx.fill(t.x, ry, t.x + TOGGLE_W, ry + TOGGLE_H, bgColor);
            // Subtle border
            gfx.fill(t.x, ry, t.x + TOGGLE_W, ry + 1, on ? 0xFF00FFB8 : 0xFF555566);
            gfx.fill(t.x, ry + TOGGLE_H - 1, t.x + TOGGLE_W, ry + TOGGLE_H, on ? 0xFF007855 : 0xFF222233);
            // LED dot
            int dotColor = on ? 0xFFFFFFFF : 0xFF666677;
            gfx.fill(t.x + 6, ry + 8, t.x + 12, ry + 14, dotColor);
            // Label
            gfx.drawString(this.font, t.label, t.x + 18, ry + 7, COLOR_TOGGLE_TEXT, false);
        }

        // Render sliders
        for (SliderWidget s : sliders) {
            int ry = s.y - scrollOffset;
            if (ry + SLIDER_H + 16 < clipY1 || ry > clipY2) continue;

            // Slider label
            gfx.drawString(this.font, s.label, s.x, ry, COLOR_CATEGORY, false);

            // Slider track
            gfx.fill(s.x, ry + 12, s.x + SLIDER_W, ry + 12 + SLIDER_H, COLOR_SLIDER_BG);

            // Slider fill
            float fraction = (s.getter.get() - s.min) / (s.max - s.min);
            int fillW = (int)(fraction * SLIDER_W);
            gfx.fill(s.x, ry + 12, s.x + fillW, ry + 12 + SLIDER_H, COLOR_SLIDER_FILL);

            // Slider handle
            int hx = s.x + fillW - 2;
            gfx.fill(hx, ry + 10, hx + 4, ry + 12 + SLIDER_H + 2, 0xFFFFFFFF);

            // Value text
            String valStr = String.format(s.format, s.getter.get());
            gfx.drawString(this.font, valStr, s.x + SLIDER_W + 6, ry + 14, COLOR_SLIDER_TEXT, false);
        }

        gfx.disableScissor();

        // Scroll indicator (if needed)
        if (maxScroll() > 0) {
            float scrollFrac = (float) scrollOffset / maxScroll();
            int scrollBarH = (int)((float)(PANEL_H - 50) / (totalContentHeight()) * (PANEL_H - 50));
            scrollBarH = Math.max(20, scrollBarH);
            int scrollBarY = panelY + 42 + (int)(scrollFrac * (PANEL_H - 50 - scrollBarH));
            gfx.fill(panelX + PANEL_W - 5, panelY + 42, panelX + PANEL_W - 2, panelY + PANEL_H - 2, 0xFF222233);
            gfx.fill(panelX + PANEL_W - 5, scrollBarY, panelX + PANEL_W - 2, scrollBarY + scrollBarH, 0xFF00C896);
        }

        // Close hint
        gfx.drawString(this.font, "Press G or ESC to close",
                panelX + PANEL_W - this.font.width("Press G or ESC to close") - 6,
                panelY + PANEL_H + 4,
                0xFF666677, false);

        super.render(gfx, mouseX, mouseY, delta);
    }

    // ── Mouse clicks ──────────────────────────────────────────────────────
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            // Toggle clicks
            for (ToggleButton t : toggles) {
                int ry = t.y - scrollOffset;
                if (mx >= t.x && mx <= t.x + TOGGLE_W && my >= ry && my <= ry + TOGGLE_H) {
                    t.setter.accept(!t.getter.get());
                    return true;
                }
            }
            // Slider drag start
            for (SliderWidget s : sliders) {
                int ry = s.y - scrollOffset;
                if (mx >= s.x && mx <= s.x + SLIDER_W && my >= ry + 12 && my <= ry + 12 + SLIDER_H) {
                    s.dragging = true;
                    updateSlider(s, mx);
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0) {
            for (SliderWidget s : sliders) {
                if (s.dragging) {
                    updateSlider(s, mx);
                    return true;
                }
            }
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        for (SliderWidget s : sliders) s.dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    private void updateSlider(SliderWidget s, double mx) {
        float frac = (float)((mx - s.x) / SLIDER_W);
        frac = Math.max(0f, Math.min(1f, frac));
        float value = s.min + frac * (s.max - s.min);
        // Round to 1 decimal
        value = Math.round(value * 10f) / 10f;
        s.setter.accept(value);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hScroll, double vScroll) {
        scrollOffset -= (int)(vScroll * SCROLL_SPEED);
        scrollOffset = Math.max(0, Math.min(maxScroll(), scrollOffset));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Allow G key to toggle the menu
        if (keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_G) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Don't pause the game
    }

    // ── Inner widget classes ───────────────────────────────────────────────
    private static class ToggleButton {
        String label;
        Supplier<Boolean> getter;
        Consumer<Boolean> setter;
        int x, y;

        ToggleButton(String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
            this.label  = label;
            this.getter = getter;
            this.setter = setter;
        }
    }

    private static class SliderWidget {
        String label;
        float min, max;
        Supplier<Float> getter;
        Consumer<Float> setter;
        String format;
        int x, y;
        boolean dragging = false;

        SliderWidget(String label, float min, float max,
                     Supplier<Float> getter, Consumer<Float> setter, String format) {
            this.label  = label;
            this.min    = min;
            this.max    = max;
            this.getter = getter;
            this.setter = setter;
            this.format = format;
        }
    }
}
