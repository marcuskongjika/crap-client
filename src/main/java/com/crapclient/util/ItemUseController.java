package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

/**
 * Uses a hotbar item that needs the use key held (food, drinkable potions):
 * switches to the slot, holds right-click until the item is consumed, then
 * switches back. One use at a time, shared by AutoEat and AutoPotion.
 */
public final class ItemUseController {

    private static final Minecraft mc = Minecraft.getMinecraft();

    private static boolean active = false;
    private static int previousSlot = -1;
    private static int ticks = 0;
    private static boolean started = false;

    private ItemUseController() {}

    public static boolean isBusy() {
        return active;
    }

    /** Begin using the item in hotbar slot {@code slot}. Returns false if busy. */
    public static boolean start(int slot) {
        if (active || mc.thePlayer == null) return false;
        ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
        if (stack == null) return false;
        previousSlot = mc.thePlayer.inventory.currentItem;
        mc.thePlayer.inventory.currentItem = slot;
        active = true;
        ticks = 0;
        // Start using right away: if the use key were held first, vanilla's own
        // right-click could interact with whatever block we're looking at.
        mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
        started = mc.thePlayer.isUsingItem();
        if (!started) {
            finish();
            return false;
        }
        KeyUtil.setHeld(mc.gameSettings.keyBindUseItem, true);
        return true;
    }

    /** Call once per client tick (START). */
    public static void tick() {
        if (!active) return;
        if (mc.thePlayer == null) {
            reset();
            return;
        }
        ticks++;
        if (!mc.thePlayer.isUsingItem() || ticks > 60) {
            finish();
            return;
        }
        KeyUtil.setHeld(mc.gameSettings.keyBindUseItem, true);
    }

    private static void finish() {
        if (mc.thePlayer != null && previousSlot >= 0) {
            if (mc.thePlayer.isUsingItem()) mc.playerController.onStoppedUsingItem(mc.thePlayer);
            mc.thePlayer.inventory.currentItem = previousSlot;
        }
        reset();
    }

    private static void reset() {
        KeyUtil.restore(mc.gameSettings.keyBindUseItem);
        active = false;
        started = false;
        previousSlot = -1;
        ticks = 0;
    }
}
