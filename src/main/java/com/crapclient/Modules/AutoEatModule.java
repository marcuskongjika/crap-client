package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.ItemUseController;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Eats the most filling food in your hotbar when hunger drops. Singleplayer only. */
public class AutoEatModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting hunger = addSetting(new NumberSetting("Hunger", 14, 1, 19, 1));

    public AutoEatModule() {
        super("AutoEat", Category.UTILITY);
        setDescription("Eats automatically when hungry.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.currentScreen != null || ItemUseController.isBusy()) return;
        if (mc.thePlayer.isUsingItem() || mc.thePlayer.capabilities.isCreativeMode) return;
        if (mc.thePlayer.getFoodStats().getFoodLevel() > hunger.getValue()) return;

        int best = -1;
        int bestHeal = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.thePlayer.inventory.mainInventory[i];
            if (s == null || !(s.getItem() instanceof ItemFood)) continue;
            int heal = ((ItemFood) s.getItem()).getHealAmount(s);
            if (heal > bestHeal) {
                bestHeal = heal;
                best = i;
            }
        }
        if (best >= 0) ItemUseController.start(best);
    }
}
