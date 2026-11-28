package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Switches to your strongest melee weapon just before you hit. Singleplayer only. */
public class AutoWeaponModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public AutoWeaponModule() {
        super("AutoWeapon", Category.COMBAT);
        setDescription("Selects your best weapon when you attack.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isEnabled() || event.entityPlayer != mc.thePlayer) return;
        int best = -1;
        double bestDmg = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.thePlayer.inventory.mainInventory[i];
            if (s == null) continue;
            double dmg = weaponScore(s);
            if (dmg > bestDmg) {
                bestDmg = dmg;
                best = i;
            }
        }
        if (best >= 0) mc.thePlayer.inventory.currentItem = best;
    }

    private static double weaponScore(ItemStack s) {
        if (s.getItem() instanceof ItemSword) return 100 + ((ItemSword) s.getItem()).getDamageVsEntity();
        if (s.getItem() instanceof ItemAxe) return 50;
        return 0;
    }
}
