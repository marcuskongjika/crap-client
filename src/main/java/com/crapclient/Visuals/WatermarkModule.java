package com.crapclient.Visuals;

import com.crapclient.CrapClient;
import com.crapclient.Theme;
import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Movable client name/version tag. */
public class WatermarkModule extends HudModule {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ModeSetting style =
            addSetting(new ModeSetting("Style", "Accent", "Accent", "Rainbow", "White"));
    private final BooleanSetting background = addSetting(new BooleanSetting("Background", true));

    public WatermarkModule() {
        super("Watermark");
        setDescription("Client name and version tag.");
        setEnabled(true);
    }

    @Override
    protected int defaultX() {
        return 2;
    }

    @Override
    protected int defaultY() {
        return 2;
    }

    @Override
    public int getWidth() {
        return Render2D.width("CrapClient " + CrapClient.VERSION) + 8;
    }

    @Override
    public int getHeight() {
        return 13;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (!shouldRender()) return;
        int x = getPosX();
        int y = getPosY();

        int accent = style.is("Rainbow") ? Theme.rainbow(0) : style.is("White") ? 0xFFFFFFFF : Theme.getAccent();
        if (background.getValue()) {
            Render2D.rect(x, y, x + getWidth(), y + getHeight(), 0x90000000);
            Render2D.rect(x, y, x + 2, y + getHeight(), accent);
        }
        float tx = x + 5, ty = y + 3;
        Render2D.text("Crap", tx, ty, accent);
        tx += Render2D.width("Crap");
        Render2D.text("Client ", tx, ty, Theme.TEXT);
        tx += Render2D.width("Client ");
        Render2D.text(CrapClient.VERSION, tx, ty, Theme.TEXT_DIM);
    }
}
