package com.crapclient.Visuals;

import com.crapclient.Modules.Category;
import com.crapclient.Modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Base class for a HUD element that can be dragged in the ClickGUI.
 * Until moved, the position follows the subclass default (recomputed each frame,
 * so it stays correct when the window is resized). Positions are always clamped
 * to the visible screen.
 */
public abstract class HudModule extends Module implements MovableHud {

    private boolean custom = false;
    private int posX, posY;

    protected HudModule(String name) {
        super(name, Category.RENDER);
        setHidden(true);
    }

    @Override
    public int getPosX() {
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        int x = custom ? posX : defaultX();
        return Math.max(0, Math.min(x, sr.getScaledWidth() - getWidth()));
    }

    @Override
    public int getPosY() {
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        int y = custom ? posY : defaultY();
        return Math.max(0, Math.min(y, sr.getScaledHeight() - getHeight()));
    }

    @Override
    public void setPos(int x, int y) {
        this.posX = x;
        this.posY = y;
        this.custom = true;
    }

    public void resetPos() {
        custom = false;
    }

    public boolean hasCustomPos() {
        return custom;
    }

    /** True if the HUD should be drawn this frame (enabled, not hidden by F1/F3). */
    protected boolean shouldRender() {
        Minecraft mc = Minecraft.getMinecraft();
        return isEnabled() && mc.thePlayer != null && !mc.gameSettings.showDebugInfo && !mc.gameSettings.hideGUI;
    }

    protected abstract int defaultX();

    protected abstract int defaultY();
}
