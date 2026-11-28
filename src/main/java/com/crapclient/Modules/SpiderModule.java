package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Climb walls by holding into them. Singleplayer only. */
public class SpiderModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public SpiderModule() {
        super("Spider", Category.MOVEMENT);
        setDescription("Climb walls like a spider.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (mc.thePlayer.isCollidedHorizontally
                && (mc.thePlayer.movementInput.moveForward != 0 || mc.thePlayer.movementInput.moveStrafe != 0)) {
            mc.thePlayer.motionY = 0.2;
        }
    }
}
