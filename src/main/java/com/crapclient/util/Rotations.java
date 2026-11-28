package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/**
 * Client-side visual rotations. A module sets a desired yaw/pitch each tick; the
 * player's own model (head, body and pitch) is turned to match while rendering, so
 * in third person (F5) and in the held-item view it looks like you are aiming at a
 * target or placing a block — without moving the camera.
 *
 * This is purely cosmetic: it never changes where the camera points or what is
 * sent to the server, so it gives no gameplay advantage on its own. Modules that
 * need the real view to move (e.g. ClickAim) still rotate the player directly.
 */
public final class Rotations {

    private static final long HOLD_MS = 200; // stay "active" this long after the last set

    private static float yaw;
    private static float pitch;
    private static long lastSet = 0L;

    private Rotations() {}

    public static void set(float yaw, float pitch) {
        Rotations.yaw = yaw;
        Rotations.pitch = pitch;
        lastSet = System.currentTimeMillis();
    }

    /** Aim the visual rotation at an entity's upper body. */
    public static void lookAt(Entity target) {
        if (target == null || Minecraft.getMinecraft().thePlayer == null) return;
        float[] rot = AimUtil.rotationsTo(target);
        set(rot[0], rot[1]);
    }

    public static boolean isActive() {
        return System.currentTimeMillis() - lastSet < HOLD_MS;
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }
}
