package com.crapclient.Modules;

import com.crapclient.AimUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

public class ClickAimModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean wasPressed = false;

    public ClickAimModule() {
        super("ClickAim");
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled()) return; // Only work if enabled
        if (event.phase != TickEvent.Phase.END || mc.theWorld == null || mc.thePlayer == null) return;

        boolean isPressed = Mouse.isButtonDown(0); // Left-click

        if (isPressed && !wasPressed) {
            AimUtil.aimAtNearestPlayer(); // Auto aim
        }

        wasPressed = isPressed;
    }
}
