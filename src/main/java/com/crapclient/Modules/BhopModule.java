package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.NumberSetting;
import com.crapclient.util.MoveUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Bunny hop: jumps automatically while moving and keeps air strafing at a set
 * speed so you can steer mid-hop. Optional fast-fall snaps you back down after the
 * apex for tighter, snappier hops. Singleplayer only.
 */
public class BhopModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting speed = addSetting(new NumberSetting("Speed", 0.36, 0.2, 1.0, 0.02));
    private final BooleanSetting fastFall = addSetting(new BooleanSetting("FastFall", true));
    private final NumberSetting fallStrength = addSetting(new NumberSetting("FallSpeed", 0.5, 0.1, 2.0, 0.1));

    public BhopModule() {
        super("Bhop", Category.MOVEMENT);
        setDescription("Auto-hops while moving. FastFall drops you quickly after the jump.");
        setSingleplayerOnly(true);
    }

    @Override
    public String getSuffix() {
        return fastFall.getValue() ? "FastFall" : null;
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
        } else if (fastFall.getValue() && mc.thePlayer.motionY < 0) {
            // once we're past the apex, accelerate the descent (pair with NoFall for no damage)
            mc.thePlayer.motionY -= 0.08 * fallStrength.getValue();
        }
        MoveUtil.setSpeed(Math.max(speed.getValue(), MoveUtil.horizontalSpeed() * 0.98));
    }
}
