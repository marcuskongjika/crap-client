package com.crapclient.Modules;

import net.minecraft.client.Minecraft;

/** Enables Minecraft's cinematic (smoothed) camera while on. Client-side only. */
public class SmoothCameraModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public SmoothCameraModule() {
        super("SmoothCamera", Category.RENDER);
        setDescription("Smooths out camera movement.");
    }

    @Override
    protected void onEnable() {
        mc.gameSettings.smoothCamera = true;
    }

    @Override
    protected void onDisable() {
        mc.gameSettings.smoothCamera = false;
    }
}
