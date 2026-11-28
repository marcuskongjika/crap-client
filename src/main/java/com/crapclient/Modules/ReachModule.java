package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

/**
 * Extends attack reach. Instead of firing a second attack, it swaps vanilla's
 * crosshair target for an entity further away just before vanilla handles the
 * click, so exactly one attack happens. Singleplayer only (the integrated server
 * accepts hits up to 6 blocks).
 */
public class ReachModule extends Module {

    private static ReachModule instance;
    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting range = addSetting(new NumberSetting("Range", 4.5, 3.0, 6.0, 0.1));

    public ReachModule() {
        super("Reach", Category.COMBAT);
        setDescription("Hit entities from further away.");
        setSingleplayerOnly(true);
        instance = this;
    }

    @Override
    public String getSuffix() {
        return range.getValue() + "m";
    }

    /** Re-targets {@code mc.objectMouseOver} if a farther entity is under the crosshair. */
    public static void extend() {
        if (instance != null && instance.isEnabled()) instance.retarget();
    }

    // HIGH so this runs before Criticals looks at objectMouseOver.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onMouse(MouseEvent event) {
        if (!isEnabled() || event.button != 0 || !event.buttonstate) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        retarget();
    }

    private void retarget() {
        MovingObjectPosition current = mc.objectMouseOver;
        if (current != null && current.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) return;

        double reach = range.getValue();
        Vec3 eye = mc.thePlayer.getPositionEyes(1.0F);
        Vec3 look = mc.thePlayer.getLook(1.0F);
        Vec3 end = eye.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);

        // never hit through a block the crosshair is already on
        double maxDist = reach;
        if (current != null && current.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            maxDist = Math.min(maxDist, eye.distanceTo(current.hitVec));
        }

        AxisAlignedBB search = mc.thePlayer.getEntityBoundingBox()
                .addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach)
                .expand(1.0D, 1.0D, 1.0D);
        List<Entity> entities = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.thePlayer, search);

        Entity best = null;
        Vec3 bestHit = null;
        double bestDist = maxDist;
        for (Entity ent : entities) {
            if (!ent.canBeCollidedWith()) continue;
            double border = ent.getCollisionBorderSize();
            AxisAlignedBB bb = ent.getEntityBoundingBox().expand(border, border, border);
            MovingObjectPosition hit = bb.calculateIntercept(eye, end);
            if (hit == null) continue;
            double d = eye.distanceTo(hit.hitVec);
            if (d < bestDist) {
                bestDist = d;
                best = ent;
                bestHit = hit.hitVec;
            }
        }

        if (best != null) {
            mc.objectMouseOver = new MovingObjectPosition(best, bestHit);
            mc.pointedEntity = best;
        }
    }
}
