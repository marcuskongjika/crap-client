package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.MoveUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Bunny hop: jumps automatically while moving and keeps air strafing at a set
 * speed so you can steer mid-hop. Singleplayer only.
 */
public class BhopModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting speed = addSetting(new NumberSetting("Speed", 0.36, 0.2, 1.0, 0.02));

    public BhopModule() {
        super("Bhop", Category.MOVEMENT);
        setDescription("Automatically hops while moving.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isOnLadder()
                || mc.thePlayer.capabilities.isFlying || mc.thePlayer.isSneaking()) return;
        if (!MoveUtil.isMoving()) return;

        if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
        }
        MoveUtil.setSpeed(Math.max(speed.getValue(), MoveUtil.horizontalSpeed() * 0.98));
    }
}
