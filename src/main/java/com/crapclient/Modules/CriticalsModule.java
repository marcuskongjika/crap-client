package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Turns ground hits into critical hits by sending a tiny hop before the attack
 * packet. Singleplayer only.
 *
 * Runs on MouseEvent, which Forge fires before vanilla processes the attack key,
 * so the hop reaches the server ahead of the attack. Other modules that attack
 * directly call {@link #beforeAttack(Entity)} first.
 */
public class CriticalsModule extends Module {

    private static CriticalsModule instance;
    private final Minecraft mc = Minecraft.getMinecraft();

    public CriticalsModule() {
        super("Criticals", Category.COMBAT);
        setDescription("Every ground hit is a critical.");
        setSingleplayerOnly(true);
        instance = this;
    }

    /** Call right before sending an attack on {@code target}. No-op if disabled. */
    public static void beforeAttack(Entity target) {
        if (instance != null && instance.isEnabled()) instance.doCrit(target);
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!isEnabled() || event.button != 0 || !event.buttonstate) return;
        if (mc.thePlayer == null || mc.currentScreen != null) return;
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
            doCrit(mop.entityHit);
        }
    }

    private void doCrit(Entity target) {
        if (!(target instanceof EntityLivingBase) || !canCrit()) return;
        double x = mc.thePlayer.posX, y = mc.thePlayer.posY, z = mc.thePlayer.posZ;
        mc.getNetHandler().addToSendQueue(new C04PacketPlayerPosition(x, y + 0.0625, z, true));
        mc.getNetHandler().addToSendQueue(new C04PacketPlayerPosition(x, y, z, false));
        mc.thePlayer.onCriticalHit(target);
    }

    private boolean canCrit() {
        return mc.thePlayer.onGround
                && !mc.thePlayer.isOnLadder()
                && !mc.thePlayer.isInWater()
                && !mc.thePlayer.isInLava()
                && !mc.thePlayer.isRiding();
    }
}
