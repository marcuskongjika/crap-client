package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.KeyUtil;
import com.crapclient.util.TargetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Holds sword block while a hostile mob is close. Singleplayer only. */
public class AuraBlockerModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting range = addSetting(new NumberSetting("Range", 4.0, 2.0, 8.0, 0.5));
    private boolean blocking = false;

    public AuraBlockerModule() {
        super("AuraBlocker", Category.COMBAT);
        setDescription("Auto-blocks with your sword when enemies are close.");
        setSingleplayerOnly(true);
    }

    @Override
    protected void onDisable() {
        release();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.currentScreen != null) {
            release();
            return;
        }
        ItemStack held = mc.thePlayer.getHeldItem();
        boolean shouldBlock = held != null && held.getItem() instanceof ItemSword
                && TargetUtil.find(range.getValue(), 360, true, true, false) != null;
        if (shouldBlock) {
            if (!mc.thePlayer.isUsingItem()) {
                mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, held);
            }
            KeyUtil.setHeld(mc.gameSettings.keyBindUseItem, true);
            blocking = true;
        } else {
            release();
        }
    }

    private void release() {
        if (!blocking) return;
        blocking = false;
        KeyUtil.restore(mc.gameSettings.keyBindUseItem);
    }
}
