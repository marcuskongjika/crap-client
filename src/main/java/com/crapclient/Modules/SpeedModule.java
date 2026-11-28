package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.MoveUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Ground speed boost. Sets a fixed speed in the input direction instead of
 * multiplying motion every tick (which compounded into runaway speed in the air).
 * Singleplayer only.
 */
public class SpeedModule extends Module {

    private static final double BASE_SPEED = 0.2873; // vanilla sprinting ground speed per tick
    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting multiplier = addSetting(new NumberSetting("Multiplier", 1.5, 1.0, 4.0, 0.1));

    public SpeedModule() {
        super("Speed", Category.MOVEMENT);
        setDescription("Move faster on the ground.");
        setSingleplayerOnly(true);
    }

    @Override
    public String getSuffix() {
        return multiplier.getValue() + "x";
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) return;
        if (!mc.thePlayer.onGround || mc.thePlayer.isSneaking() || mc.thePlayer.isInWater()
                || mc.thePlayer.isInLava() || mc.thePlayer.isOnLadder() || mc.thePlayer.capabilities.isFlying) return;
        if (!MoveUtil.isMoving()) return;
        MoveUtil.setSpeed(BASE_SPEED * multiplier.getValue());
    }
}
