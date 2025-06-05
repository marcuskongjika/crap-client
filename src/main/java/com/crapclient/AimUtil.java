package com.crapclient;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class AimUtil {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static void aimAtNearestPlayer() {
        if (mc.thePlayer == null || mc.theWorld == null) return;

        EntityPlayer closest = mc.theWorld.playerEntities.stream()
                .filter(p -> p != mc.thePlayer && !p.isDead)
                .min((a, b) -> Double.compare(mc.thePlayer.getDistanceToEntity(a), mc.thePlayer.getDistanceToEntity(b)))
                .orElse(null);

        if (closest != null) {
            aimAtEntity(closest);
        }
    }

    public static void aimAtEntity(Entity target) {
        if (target == null || mc.thePlayer == null) return;

        Vec3 playerEyes = mc.thePlayer.getPositionEyes(1.0F);
        Vec3 targetEyes = target.getPositionEyes(1.0F);

        Vec3 diff = targetEyes.subtract(playerEyes);

        double diffX = diff.xCoord;
        double diffY = diff.yCoord;
        double diffZ = diff.zCoord;

        double distXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F);
        float pitch = (float) (-Math.toDegrees(Math.atan2(diffY, distXZ)));

        mc.thePlayer.rotationYaw = yaw;
        mc.thePlayer.rotationPitch = pitch;
    }
}
