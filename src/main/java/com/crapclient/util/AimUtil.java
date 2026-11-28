package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public final class AimUtil {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private AimUtil() {}

    /** {yaw, pitch} from the player's eyes to the middle-upper body of {@code target}. */
    public static float[] rotationsTo(Entity target) {
        double dx = target.posX - mc.thePlayer.posX;
        double dz = target.posZ - mc.thePlayer.posZ;
        double dy = (target.posY + target.height * 0.75) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distXZ));
        return new float[]{yaw, MathHelper.clamp_float(pitch, -90f, 90f)};
    }

    /** Signed yaw difference (-180..180) between the crosshair and {@code target}. */
    public static float yawDelta(Entity target) {
        return MathHelper.wrapAngleTo180_float(rotationsTo(target)[0] - mc.thePlayer.rotationYaw);
    }

    /**
     * Turn toward {@code target}. {@code maxStep} limits degrees per call
     * (use 180 for an instant snap). Yaw is adjusted by the wrapped delta so the
     * camera never spins the long way round.
     */
    public static void aimAt(Entity target, float maxStep) {
        if (target == null || mc.thePlayer == null) return;
        float[] rot = rotationsTo(target);
        float dYaw = MathHelper.wrapAngleTo180_float(rot[0] - mc.thePlayer.rotationYaw);
        float dPitch = rot[1] - mc.thePlayer.rotationPitch;
        dYaw = MathHelper.clamp_float(dYaw, -maxStep, maxStep);
        dPitch = MathHelper.clamp_float(dPitch, -maxStep, maxStep);
        mc.thePlayer.rotationYaw += dYaw;
        mc.thePlayer.rotationPitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch + dPitch, -90f, 90f);
    }

    public static void aimAtEntity(Entity target) {
        aimAt(target, 180f);
    }
}
