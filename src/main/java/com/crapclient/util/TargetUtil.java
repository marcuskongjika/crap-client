package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;

/** Picks combat targets for KillAura / ClickAim. */
public final class TargetUtil {

    private TargetUtil() {}

    public static boolean isValid(Entity e, boolean players, boolean mobs, boolean animals) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(e instanceof EntityLivingBase) || e == mc.thePlayer) return false;
        EntityLivingBase l = (EntityLivingBase) e;
        if (l.isDead || l.getHealth() <= 0) return false;
        if (e instanceof EntityPlayer) return players && !((EntityPlayer) e).isSpectator();
        if (e instanceof IMob || e instanceof EntityDragon) return mobs;
        if (e instanceof EntityAnimal || e instanceof EntityVillager) return animals;
        return false;
    }

    /** In range, valid, within FOV and line of sight — used to decide whether to keep a locked target. */
    public static boolean inReach(Entity e, double range, double fov, boolean players, boolean mobs, boolean animals) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e == null || !isValid(e, players, mobs, animals)) return false;
        if (mc.thePlayer.getDistanceToEntity(e) > range) return false;
        if (fov < 360 && Math.abs(AimUtil.yawDelta(e)) > fov / 2) return false;
        return mc.thePlayer.canEntityBeSeen(e);
    }

    public static EntityLivingBase find(double range, double fov, boolean players, boolean mobs, boolean animals) {
        return find(range, fov, players, mobs, animals, false);
    }

    /**
     * Best valid target within {@code range} blocks and {@code fov} degrees of the
     * crosshair (360 = anywhere), in line of sight. {@code preferLowHealth} picks the
     * weakest reachable target instead of the closest.
     */
    public static EntityLivingBase find(double range, double fov, boolean players, boolean mobs,
                                        boolean animals, boolean preferLowHealth) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return null;
        EntityLivingBase best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity e : mc.theWorld.loadedEntityList) {
            if (!isValid(e, players, mobs, animals)) continue;
            double d = mc.thePlayer.getDistanceToEntity(e);
            if (d > range) continue;
            if (fov < 360 && Math.abs(AimUtil.yawDelta(e)) > fov / 2) continue;
            if (!mc.thePlayer.canEntityBeSeen(e)) continue;
            double score = preferLowHealth ? ((EntityLivingBase) e).getHealth() : d;
            if (score < bestScore) {
                bestScore = score;
                best = (EntityLivingBase) e;
            }
        }
        return best;
    }
}
