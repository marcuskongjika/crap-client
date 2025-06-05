package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

public class CriticalsModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean wasPressed = false;

    public CriticalsModule() {
        super("Criticals");
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled()) return; // Only activate when module is toggled on
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.theWorld == null) return;

        boolean isPressed = Mouse.isButtonDown(0); // Left click

        if (isPressed && !wasPressed && canCrit()) {
            Entity target = mc.objectMouseOver != null ? mc.objectMouseOver.entityHit : null;

            if (target instanceof EntityLivingBase) {
                doPacketCrit((EntityLivingBase) target);
            }
        }

        wasPressed = isPressed;
    }

    private boolean canCrit() {
        return mc.thePlayer.onGround
                && !mc.thePlayer.isOnLadder()
                && !mc.thePlayer.isInWater()
                && !mc.thePlayer.isRiding()
                && mc.thePlayer.motionY > -0.1 && mc.thePlayer.motionY < 0.1;
    }

    private void doPacketCrit(EntityLivingBase target) {
        double x = mc.thePlayer.posX;
        double y = mc.thePlayer.posY;
        double z = mc.thePlayer.posZ;

        mc.getNetHandler().addToSendQueue(new C04PacketPlayerPosition(x, y + 0.0625, z, true));
        mc.getNetHandler().addToSendQueue(new C04PacketPlayerPosition(x, y, z, false));

        mc.thePlayer.onCriticalHit(target); // Visual
    }
}
