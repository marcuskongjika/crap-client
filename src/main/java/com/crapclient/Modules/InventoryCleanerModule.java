package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Throws out junk items from your inventory, keeping gear, food and blocks. Singleplayer only. */
public class InventoryCleanerModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting delay = addSetting(new NumberSetting("Delay", 4, 1, 20, 1));
    private int cooldown = 0;

    public InventoryCleanerModule() {
        super("InventoryCleaner", Category.UTILITY);
        setDescription("Drops useless items from your inventory.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        if (mc.currentScreen != null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        for (int i = 9; i < 36; i++) {
            ItemStack s = mc.thePlayer.inventory.mainInventory[i];
            if (s != null && isJunk(s)) {
                mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, i, 1, 4, mc.thePlayer); // throw all
                cooldown = delay.getInt();
                return;
            }
        }
    }

    private static boolean isJunk(ItemStack s) {
        Object item = s.getItem();
        return !(item instanceof ItemSword || item instanceof ItemTool || item instanceof ItemPickaxe
                || item instanceof ItemAxe || item instanceof ItemSpade || item instanceof ItemArmor
                || item instanceof ItemFood || item instanceof ItemBlock);
    }
}
