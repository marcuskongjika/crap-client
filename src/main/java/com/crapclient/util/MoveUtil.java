package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;

public final class MoveUtil {

    private MoveUtil() {}

    public static boolean isMoving() {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        return p != null && (p.movementInput.moveForward != 0 || p.movementInput.moveStrafe != 0);
    }

    /** Direction the player is trying to move in, in radians, from WASD + yaw. */
    public static double direction() {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        float yaw = p.rotationYaw;
        float forward = p.movementInput.moveForward;
        float strafe = p.movementInput.moveStrafe;
        if (forward < 0) yaw += 180;
        float mult = forward < 0 ? -0.5f : forward > 0 ? 0.5f : 1f;
        if (strafe > 0) yaw -= 90 * mult;
        if (strafe < 0) yaw += 90 * mult;
        return Math.toRadians(yaw);
    }

    /** Set horizontal speed in the input direction (blocks per tick). */
    public static void setSpeed(double speed) {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (!isMoving()) {
            return;
        }
        double dir = direction();
        p.motionX = -Math.sin(dir) * speed;
        p.motionZ = Math.cos(dir) * speed;
    }

    public static double horizontalSpeed() {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        return Math.sqrt(p.motionX * p.motionX + p.motionZ * p.motionZ);
    }
}
