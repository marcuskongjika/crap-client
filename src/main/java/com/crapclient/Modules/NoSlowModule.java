package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Removes the slowdown while using items (eating, drinking, blocking, bow).
 * Restores your real movement input the instant you stop. Singleplayer only.
 */
public class NoSlowModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public NoSlowModule() {
        super("NoSlow", Category.MOVEMENT);
        setDescription("No slowdown while using items.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (mc.thePlayer.isUsingItem()) {
            // vanilla multiplies input by 0.2 while using; pre-scale by 5 to cancel it
            mc.thePlayer.movementInput.moveForward *= 5.0f;
            mc.thePlayer.movementInput.moveStrafe *= 5.0f;
        }
    }
}
