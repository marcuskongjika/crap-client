package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class SprintModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public SprintModule() {
        super("Sprint");
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;

        mc.thePlayer.setSprinting(true);
    }
}
