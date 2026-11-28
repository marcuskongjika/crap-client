package com.crapclient;

import com.crapclient.util.Rotations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Applies {@link Rotations} to the local player's model during rendering only, then
 * restores the real values afterwards. This makes the third-person model and the
 * held item visibly aim where a module is "looking", without touching the camera.
 */
public class RotationHandler {

    private final Minecraft mc = Minecraft.getMinecraft();

    private boolean swapped;
    private float yaw, prevYaw, pitch, prevPitch, headYaw, prevHeadYaw, bodyYaw, prevBodyYaw;

    @SubscribeEvent
    public void onPre(RenderPlayerEvent.Pre event) {
        if (event.entityPlayer != mc.thePlayer || !Rotations.isActive()) return;
        EntityPlayer p = event.entityPlayer;
        // save
        yaw = p.rotationYaw;
        prevYaw = p.prevRotationYaw;
        pitch = p.rotationPitch;
        prevPitch = p.prevRotationPitch;
        headYaw = p.rotationYawHead;
        prevHeadYaw = p.prevRotationYawHead;
        bodyYaw = p.renderYawOffset;
        prevBodyYaw = p.prevRenderYawOffset;
        // apply (no interpolation: set prev == current so the model doesn't whip around)
        float ry = Rotations.yaw(), rp = Rotations.pitch();
        p.rotationYaw = p.prevRotationYaw = ry;
        p.rotationPitch = p.prevRotationPitch = rp;
        p.rotationYawHead = p.prevRotationYawHead = ry;
        p.renderYawOffset = p.prevRenderYawOffset = ry;
        swapped = true;
    }

    @SubscribeEvent
    public void onPost(RenderPlayerEvent.Post event) {
        if (!swapped || event.entityPlayer != mc.thePlayer) return;
        EntityPlayer p = event.entityPlayer;
        p.rotationYaw = yaw;
        p.prevRotationYaw = prevYaw;
        p.rotationPitch = pitch;
        p.prevRotationPitch = prevPitch;
        p.rotationYawHead = headYaw;
        p.prevRotationYawHead = prevHeadYaw;
        p.renderYawOffset = bodyYaw;
        p.prevRenderYawOffset = prevBodyYaw;
        swapped = false;
    }
}
