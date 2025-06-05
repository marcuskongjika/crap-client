package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

public class KeepSprintModule extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    public KeepSprintModule() {
        super("KeepSprint");
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (mc.currentScreen != null) return;

        boolean isClicking = Mouse.isButtonDown(0);
        MovingObjectPosition mop = mc.objectMouseOver;
        boolean aimingAtEntity = (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY);

        if (isClicking && aimingAtEntity) {
            // 1) Store pre‐slowdown motion
            double prevX = mc.thePlayer.motionX;
            double prevZ = mc.thePlayer.motionZ;

            mc.thePlayer.swingItem();
            mc.thePlayer.setSprinting(true);

            mc.thePlayer.motionX = prevX;
            mc.thePlayer.motionZ = prevZ;
        }
    }
}
