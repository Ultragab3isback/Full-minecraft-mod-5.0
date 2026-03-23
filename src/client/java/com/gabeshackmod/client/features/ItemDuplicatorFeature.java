package com.gabeshackmod.client.features;

import com.gabeshackmod.client.ModConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemDuplicatorFeature {

    /**
     * Called once when the user toggles item duplicator ON via the menu.
     * Duplicates the currently held item by sending a creative-mode set-slot
     * packet. Only works reliably on servers where the player has creative
     * permissions, or in single-player.
     */
    public static void duplicateHeldItem(Minecraft mc) {
        if (!ModConfig.itemDuplicator) return;
        if (mc.player == null) return;

        Player player = mc.player;
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) return;

        // Fill the held stack to max stack size
        ItemStack full = held.copy();
        full.setCount(full.getMaxStackSize());

        int slot = player.getInventory().selected;
        // Send creative-mode slot packet — slot 36 = first hotbar slot
        int networkSlot = 36 + slot;

        if (mc.getConnection() != null) {
            mc.getConnection().send(new ServerboundSetCreativeModeSlotPacket(networkSlot, full));
        }

        // Also update locally
        player.getInventory().setItem(slot, full);
    }

    /**
     * Tick: if item duplicator is on, continuously fill held stack.
     */
    public static void tick(Minecraft mc) {
        if (!ModConfig.itemDuplicator) return;
        if (mc.player == null) return;
        if (mc.screen != null) return;

        duplicateHeldItem(mc);
    }
}
