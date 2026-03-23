package com.gabeshackmod.client;

/**
 * Central config/state store for all hack features.
 * All fields default to OFF (false) or safe neutral values.
 */
public class ModConfig {

    // ── Toggles ────────────────────────────────────────────────────────────
    public static boolean extraSpeed       = false;
    public static boolean flight           = false;
    public static boolean invincibility    = false;
    public static boolean extraDamage      = false;
    public static boolean freecam          = false;
    public static boolean freelook         = false;
    public static boolean itemDuplicator   = false;
    public static boolean autoClicker      = false;
    public static boolean playerESP        = false;
    public static boolean chestESP         = false;
    public static boolean shulkerESP       = false;
    public static boolean jesus            = false;
    public static boolean noFallDamage     = false;
    public static boolean extraReach       = false;
    public static boolean healthIndicators = false;
    public static boolean armorHUD         = false;

    // ── Sliders / customizable values ──────────────────────────────────────
    /** Speed multiplier: 1.0 = normal, up to 10.0 */
    public static float speedMultiplier    = 3.0f;

    /** Extra damage multiplier added on top of base: 1.0 = normal, up to 10.0 */
    public static float damageMultiplier   = 2.0f;

    /** Auto-clicker clicks per second: 1–20 */
    public static float autoClickerCPS     = 10.0f;

    /** Extra reach in blocks added on top of default (3.0): 0–10 */
    public static float extraReachBlocks   = 3.0f;
}
