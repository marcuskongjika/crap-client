package com.crapclient.Modules;

import net.minecraft.client.Minecraft;

/**
 * Stops the view from bobbing while walking. Toggles the vanilla "View Bobbing"
 * option and restores whatever it was when turned off. Client-side only.
 */
public class NoBobModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean previous;

    public NoBobModule() {
        super("NoBob", Category.RENDER);
        setDescription("Removes view bobbing while walking.");
    }

    @Override
    protected void onEnable() {
        previous = mc.gameSettings.viewBobbing;
        mc.gameSettings.viewBobbing = false;
    }

    @Override
    protected void onDisable() {
        mc.gameSettings.viewBobbing = previous;
    }
}
