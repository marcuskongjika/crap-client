package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Maxes out gamma while enabled and restores your setting when disabled. */
public class FullBrightModule extends Module {

    private static final float BRIGHT = 100.0f;
    private final Minecraft mc = Minecraft.getMinecraft();
    private float previousGamma = 1.0f;

    public FullBrightModule() {
        super("FullBright", Category.RENDER);
        setDescription("Makes the world fully bright.");
    }

    @Override
    protected void onEnable() {
        if (mc.gameSettings.gammaSetting < BRIGHT) previousGamma = mc.gameSettings.gammaSetting;
        mc.gameSettings.gammaSetting = BRIGHT;
    }

    @Override
    protected void onDisable() {
        mc.gameSettings.gammaSetting = Math.min(previousGamma, 1.0f);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        // re-apply if the video settings screen reset it
        if (isEnabled() && event.phase == TickEvent.Phase.END && mc.gameSettings.gammaSetting < BRIGHT) {
            previousGamma = mc.gameSettings.gammaSetting;
            mc.gameSettings.gammaSetting = BRIGHT;
        }
    }
}
