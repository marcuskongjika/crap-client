package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Removes screen-covering overlays: the pumpkin-head view and the fire overlay.
 * Client-side only.
 */
public class AntiBlindModule extends Module {

    private final BooleanSetting pumpkin = addSetting(new BooleanSetting("Pumpkin", true));
    private final BooleanSetting fire = addSetting(new BooleanSetting("Fire", false));

    public AntiBlindModule() {
        super("AntiBlind", Category.RENDER);
        setDescription("Hides pumpkin and fire screen overlays.");
    }

    @SubscribeEvent
    public void onOverlay(RenderBlockOverlayEvent event) {
        if (!isEnabled()) return;
        if (event.overlayType == RenderBlockOverlayEvent.OverlayType.BLOCK && pumpkin.getValue()) {
            event.setCanceled(true);
        } else if (event.overlayType == RenderBlockOverlayEvent.OverlayType.FIRE && fire.getValue()) {
            event.setCanceled(true);
        }
    }
}
