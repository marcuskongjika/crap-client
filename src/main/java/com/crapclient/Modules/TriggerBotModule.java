package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.TargetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Attacks whatever your crosshair is already on, with a short delay. Singleplayer only. */
public class TriggerBotModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting delay = addSetting(new NumberSetting("Delay", 120, 0, 500, 10));
    private final boolean mobsOnly = false;
    private long last = 0L;

    public TriggerBotModule() {
        super("TriggerBot", Category.COMBAT);
        setDescription("Attacks the entity under your crosshair.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.currentScreen != null) return;
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) return;
        if (!TargetUtil.isValid(mop.entityHit, true, true, true)) return;
        if (System.currentTimeMillis() - last < delay.getValue()) return;
        last = System.currentTimeMillis();
        CriticalsModule.beforeAttack(mop.entityHit);
        mc.thePlayer.swingItem();
        mc.playerController.attackEntity(mc.thePlayer, mop.entityHit);
    }
}
