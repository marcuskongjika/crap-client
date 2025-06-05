package com.crapclient.Modules;

import com.crapclient.AimUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class KillAuraModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public KillAuraModule() {
        super("KillAura");
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.theWorld == null) return;

        EntityPlayer target = mc.theWorld.playerEntities.stream()
                .filter(p -> p != mc.thePlayer && !p.isDead && mc.thePlayer.canEntityBeSeen(p))
                .min((a, b) -> Double.compare(mc.thePlayer.getDistanceToEntity(a), mc.thePlayer.getDistanceToEntity(b)))
                .orElse(null);

        if (target != null && mc.thePlayer.getDistanceToEntity(target) <= mc.playerController.getBlockReachDistance()) {
            AimUtil.aimAtEntity(target);

            double prevX = mc.thePlayer.motionX;
            double prevZ = mc.thePlayer.motionZ;

            mc.playerController.attackEntity(mc.thePlayer, target);
            mc.thePlayer.swingItem();
            mc.thePlayer.setSprinting(true);

            mc.thePlayer.motionX = prevX;
            mc.thePlayer.motionZ = prevZ;
        }
    }
}
