package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.MoveUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Lets you steer freely in mid-air at a set speed. Singleplayer only. */
public class StrafeModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting speed = addSetting(new NumberSetting("Speed", 0.28, 0.2, 0.6, 0.01));

    public StrafeModule() {
        super("Strafe", Category.MOVEMENT);
        setDescription("Full air control.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (mc.thePlayer.onGround || mc.thePlayer.capabilities.isFlying) return;
        if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava()) return;
        if (MoveUtil.isMoving()) MoveUtil.setSpeed(speed.getValue());
    }
}
