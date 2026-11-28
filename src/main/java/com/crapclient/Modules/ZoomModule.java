package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** While enabled, zooms the view. Scroll to change the amount. Client-side only. */
public class ZoomModule extends Module {

    private final NumberSetting amount = addSetting(new NumberSetting("Amount", 3.0, 1.5, 10.0, 0.5));

    public ZoomModule() {
        super("Zoom", Category.RENDER);
        setDescription("Zooms your view in. Scroll to adjust.");
    }

    @Override
    public String getSuffix() {
        return amount.getInt() + "x";
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent event) {
        if (isEnabled()) event.newfov = event.fov / (float) amount.getValue();
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!isEnabled() || event.dwheel == 0 || Minecraft.getMinecraft().currentScreen != null) return;
        amount.setValue(amount.getValue() + (event.dwheel > 0 ? 0.5 : -0.5));
        event.setCanceled(true); // don't also change the held slot
    }
}
