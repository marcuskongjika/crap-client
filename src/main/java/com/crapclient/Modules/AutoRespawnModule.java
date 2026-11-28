package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Skips the death screen. Does nothing in hardcore worlds. */
public class AutoRespawnModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public AutoRespawnModule() {
        super("AutoRespawn", Category.UTILITY);
        setDescription("Respawns instantly after death.");
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (!(mc.currentScreen instanceof GuiGameOver)) return;
        if (mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) return;
        mc.thePlayer.respawnPlayer();
        mc.displayGuiScreen(null);
    }
}
