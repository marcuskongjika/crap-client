package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Refills the held stack from a matching stack in your inventory when it runs low,
 * so your hotbar slot never empties mid-use. Singleplayer only.
 */
public class ReplenishModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private int cooldown = 0;

    public ReplenishModule() {
        super("Replenish", Category.UTILITY);
        setDescription("Refills your held stack from your inventory.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        if (mc.currentScreen != null || mc.thePlayer.inventory.getItemStack() != null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        int slot = mc.thePlayer.inventory.currentItem;
        ItemStack held = mc.thePlayer.inventory.getStackInSlot(slot);
        if (held != null && held.stackSize > 2) return;

        for (int i = 9; i < 36; i++) {
            ItemStack s = mc.thePlayer.inventory.mainInventory[i];
            if (s == null || (held != null && !matches(s, held))) continue;
            if (held != null && s.stackSize + held.stackSize > s.getMaxStackSize()) continue;
            if (held == null) continue; // only top up an existing stack, don't grab random items
            int windowId = mc.thePlayer.inventoryContainer.windowId;
            mc.playerController.windowClick(windowId, i, 0, 0, mc.thePlayer);           // pick up
            mc.playerController.windowClick(windowId, 36 + slot, 0, 0, mc.thePlayer);    // drop on hotbar
            mc.playerController.windowClick(windowId, i, 0, 0, mc.thePlayer);            // leftovers back
            cooldown = 4;
            return;
        }
    }

    private static boolean matches(ItemStack a, ItemStack b) {
        return a.getItem() == b.getItem() && a.getMetadata() == b.getMetadata();
    }
}
