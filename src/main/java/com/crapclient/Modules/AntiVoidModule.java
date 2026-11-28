package com.crapclient.Modules;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Catches you before you fall into the void when there is nothing below. Singleplayer only. */
public class AntiVoidModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public AntiVoidModule() {
        super("AntiVoid", Category.PLAYER);
        setDescription("Stops you falling into the void.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || event.player != mc.thePlayer) return;
        if (mc.thePlayer.capabilities.isFlying || mc.thePlayer.onGround || mc.thePlayer.motionY >= 0) return;
        if (mc.thePlayer.posY > 1) return; // only near the bottom of the world
        AxisAlignedBB below = mc.thePlayer.getEntityBoundingBox().offset(0, -mc.thePlayer.posY, 0);
        if (mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, below).isEmpty()
                && !mc.theWorld.isMaterialInBB(below, Material.water)) {
            mc.thePlayer.motionY = 0; // hover
            mc.thePlayer.fallDistance = 0;
        }
    }
}
