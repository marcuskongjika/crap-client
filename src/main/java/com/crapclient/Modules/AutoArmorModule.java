package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Equips the best armor in your inventory into empty or worse armor slots, one
 * click at a time with a delay. Singleplayer only.
 *
 * Player container slot layout: 5-8 armor (helmet..boots), 9-35 main, 36-44 hotbar.
 */
public class AutoArmorModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting delay = addSetting(new NumberSetting("Delay", 4, 1, 20, 1));
    private int cooldown = 0;

    public AutoArmorModule() {
        super("AutoArmor", Category.UTILITY);
        setDescription("Automatically equips your best armor.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.playerController == null) return;
        if (mc.currentScreen != null && !(mc.currentScreen instanceof GuiInventory)) return;
        if (mc.thePlayer.inventory.getItemStack() != null) return; // holding an item on the cursor
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        int windowId = mc.thePlayer.inventoryContainer.windowId;
        // armorType: 0 helmet, 1 chest, 2 legs, 3 boots; armorInventory index = 3 - armorType
        for (int type = 0; type < 4; type++) {
            ItemStack worn = mc.thePlayer.inventory.armorInventory[3 - type];
            int bestSlot = -1;
            int bestValue = value(worn);
            for (int i = 0; i < 36; i++) {
                ItemStack s = mc.thePlayer.inventory.mainInventory[i];
                if (s == null || !(s.getItem() instanceof ItemArmor)) continue;
                if (((ItemArmor) s.getItem()).armorType != type) continue;
                int v = value(s);
                if (v > bestValue) {
                    bestValue = v;
                    bestSlot = i;
                }
            }
            if (bestSlot < 0) continue;

            int containerSlot = bestSlot < 9 ? bestSlot + 36 : bestSlot;
            if (worn != null) {
                // take the worse piece off first (shift-click into inventory)
                if (mc.thePlayer.inventory.getFirstEmptyStack() < 0) continue;
                mc.playerController.windowClick(windowId, 5 + type, 0, 1, mc.thePlayer);
            } else {
                mc.playerController.windowClick(windowId, containerSlot, 0, 1, mc.thePlayer);
            }
            cooldown = delay.getInt();
            return; // one action per cooldown
        }
    }

    private static int value(ItemStack s) {
        if (s == null || !(s.getItem() instanceof ItemArmor)) return -1;
        ItemArmor a = (ItemArmor) s.getItem();
        // protection points dominate; enchantments break ties
        return a.damageReduceAmount * 100 + (s.isItemEnchanted() ? s.getEnchantmentTagList().tagCount() : 0);
    }
}
