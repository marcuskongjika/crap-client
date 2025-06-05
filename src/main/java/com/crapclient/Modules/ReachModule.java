package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

import java.util.List;

public class ReachModule extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    /** Have we already processed the current LMB hold? Used to detect “just pressed.” */
    private boolean wasClicking = false;

    public ReachModule() {
        super("Reach");
        // Optionally bind this module to a key here, e.g.:
        // setKeyBind(org.lwjgl.input.Keyboard.KEY_R);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        // Only run after vanilla movement/input has been processed:
        if (event.phase != TickEvent.Phase.END) return;
        if (!isEnabled()) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (mc.currentScreen != null) return; // skip when a GUI is open

        boolean isClickingNow = Mouse.isButtonDown(0);

        // Detect the edge: “just pressed” this tick
        if (isClickingNow && !wasClicking) {
            // Perform a custom reach attack
            attackWithExtendedReach(5.0D);
        }

        wasClicking = isClickingNow;
    }

    /**
     * Raytrace out to `reachDist` blocks and attack the closest entity under your crosshair.
     */
    private void attackWithExtendedReach(double reachDist) {
        Vec3 eyePos = mc.thePlayer.getPositionEyes(1.0F);
        Vec3 lookVec = mc.thePlayer.getLook(1.0F);
        Vec3 reachVec = eyePos.addVector(
                lookVec.xCoord * reachDist,
                lookVec.yCoord * reachDist,
                lookVec.zCoord * reachDist
        );

        // Build a bounding box extending from player to reachVec, plus a 1‐block margin
        AxisAlignedBB searchBB = mc.thePlayer.getEntityBoundingBox()
                .addCoord(lookVec.xCoord * reachDist, lookVec.yCoord * reachDist, lookVec.zCoord * reachDist)
                .expand(1.0D, 1.0D, 1.0D);

        List<Entity> entitiesInRange = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.thePlayer, searchBB);

        Entity closestEntity = null;
        double nearestDistance = reachDist;

        for (Entity ent : entitiesInRange) {
            if (ent.canBeCollidedWith()) {
                double borderSize = ent.getCollisionBorderSize();
                AxisAlignedBB entBB = ent.getEntityBoundingBox().expand(borderSize, borderSize, borderSize);
                MovingObjectPosition intercept = entBB.calculateIntercept(eyePos, reachVec);
                if (intercept != null) {
                    double hitDistance = eyePos.distanceTo(intercept.hitVec);
                    if (hitDistance < nearestDistance) {
                        nearestDistance = hitDistance;
                        closestEntity = ent;
                    }
                }
            }
        }

        if (closestEntity != null) {
            // Swing the item client‐side
            mc.thePlayer.swingItem();
            // Send the attack to the server
            mc.playerController.attackEntity(mc.thePlayer, closestEntity);
            // Force sprint to stay on
            mc.thePlayer.setSprinting(true);
        }
    }
}
