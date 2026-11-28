package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.ItemUseController;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.List;

/**
 * Uses a healing / regeneration potion from the hotbar when health is low.
 * Splash potions are thrown straight down; drinkable ones are drunk fully.
 * Singleplayer only.
 */
public class AutoPotionModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting health = addSetting(new NumberSetting("Health", 10, 2, 19, 1));
    private int cooldown = 0;

    public AutoPotionModule() {
        super("AutoPotion", Category.UTILITY);
        setDescription("Uses healing potions when health is low.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (!isEnabled() || mc.thePlayer == null || mc.currentScreen != null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (ItemUseController.isBusy() || mc.thePlayer.getHealth() > health.getValue()) return;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
            if (!isHealing(stack)) continue;
            if (ItemPotion.isSplash(stack.getMetadata())) {
                throwDown(i, stack);
                cooldown = 10; // let the heal land before checking again
            } else {
                ItemUseController.start(i);
            }
            return;
        }
    }

    private void throwDown(int slot, ItemStack stack) {
        int prev = mc.thePlayer.inventory.currentItem;
        mc.thePlayer.inventory.currentItem = slot;
        float yaw = mc.thePlayer.rotationYaw, pitch = mc.thePlayer.rotationPitch;
        boolean ground = mc.thePlayer.onGround;
        // the server throws in the direction it last saw us look
        mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(yaw, 90f, ground));
        mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, stack);
        mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(yaw, pitch, ground));
        mc.thePlayer.inventory.currentItem = prev;
    }

    private static boolean isHealing(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemPotion)) return false;
        List<PotionEffect> effects = ((ItemPotion) stack.getItem()).getEffects(stack);
        if (effects == null) return false;
        for (PotionEffect e : effects) {
            if (e.getPotionID() == Potion.heal.id || e.getPotionID() == Potion.regeneration.id) return true;
        }
        return false;
    }
}
