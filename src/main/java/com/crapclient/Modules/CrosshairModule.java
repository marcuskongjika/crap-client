package com.crapclient.Modules;

import com.crapclient.Theme;
import com.crapclient.Visuals.Render2D;
import com.crapclient.settings.ModeSetting;
import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Replaces the vanilla crosshair with a custom cross. Client-side only. */
public class CrosshairModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting size = addSetting(new NumberSetting("Size", 5, 1, 12, 1));
    private final NumberSetting gap = addSetting(new NumberSetting("Gap", 2, 0, 8, 1));
    private final NumberSetting thickness = addSetting(new NumberSetting("Thickness", 1, 1, 3, 1));
    private final ModeSetting color = addSetting(new ModeSetting("Color", "Accent", "Accent", "White", "Rainbow"));
    private final NumberSetting dot = addSetting(new NumberSetting("Dot", 0, 0, 3, 1));

    public CrosshairModule() {
        super("Crosshair", Category.RENDER);
        setDescription("Custom crosshair.");
    }

    @SubscribeEvent
    public void onPre(RenderGameOverlayEvent.Pre event) {
        if (isEnabled() && event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            event.setCanceled(true);
            draw();
        }
    }

    private void draw() {
        if (mc.gameSettings.thirdPersonView != 0 || mc.gameSettings.hideGUI) return;
        ScaledResolution sr = new ScaledResolution(mc);
        int cx = sr.getScaledWidth() / 2;
        int cy = sr.getScaledHeight() / 2;
        int s = size.getInt(), g = gap.getInt(), t = thickness.getInt();
        int c = color.is("White") ? 0xFFFFFFFF : color.is("Rainbow") ? Theme.rainbow(0) : Theme.getAccent();

        Render2D.rect(cx - g - s, cy, cx - g, cy + t, c);          // left
        Render2D.rect(cx + g + 1, cy, cx + g + s + 1, cy + t, c);  // right
        Render2D.rect(cx, cy - g - s, cx + t, cy - g, c);          // up
        Render2D.rect(cx, cy + g + 1, cx + t, cy + g + s + 1, c);  // down
        if (dot.getInt() > 0) {
            int d = dot.getInt();
            Render2D.rect(cx - d / 2, cy - d / 2, cx - d / 2 + d, cy - d / 2 + d, c);
        }
    }
}
