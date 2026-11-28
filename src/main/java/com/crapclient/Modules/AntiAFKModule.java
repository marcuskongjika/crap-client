package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Small periodic movements so you are not flagged as idle. Only acts when you have
 * not moved or looked around for a while, so it never fights your own input.
 */
public class AntiAFKModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final BooleanSetting swing = addSetting(new BooleanSetting("Swing", true));
    private final BooleanSetting rotate = addSetting(new BooleanSetting("Rotate", true));
    private final BooleanSetting jump = addSetting(new BooleanSetting("Jump", false));

    private int idle = 0;
    private double lastX, lastZ;
    private float lastYaw;

    public AntiAFKModule() {
        super("AntiAFK", Category.UTILITY);
        setDescription("Keeps you active so you aren't kicked for being AFK.");
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.currentScreen != null) return;
        boolean moved = Math.abs(mc.thePlayer.posX - lastX) > 0.01 || Math.abs(mc.thePlayer.posZ - lastZ) > 0.01
                || mc.thePlayer.rotationYaw != lastYaw;
        lastX = mc.thePlayer.posX;
        lastZ = mc.thePlayer.posZ;
        lastYaw = mc.thePlayer.rotationYaw;

        if (moved) {
            idle = 0;
            return;
        }
        if (++idle < 100) return; // ~5 seconds of no activity
        idle = 0;
        if (rotate.getValue()) mc.thePlayer.rotationYaw += 30f;
        if (swing.getValue()) mc.thePlayer.swingItem();
        if (jump.getValue() && mc.thePlayer.onGround) mc.thePlayer.jump();
    }
}
