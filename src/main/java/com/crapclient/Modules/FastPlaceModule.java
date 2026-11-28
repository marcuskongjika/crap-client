package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.Reflect;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Lowers vanilla's 4-tick delay between right clicks. Singleplayer only. */
public class FastPlaceModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting delay = addSetting(new NumberSetting("Delay", 0, 0, 3, 1));

    public FastPlaceModule() {
        super("FastPlace", Category.WORLD);
        setDescription("Place blocks faster.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;
        try {
            if (Reflect.getRightClickDelay() > delay.getInt()) {
                Reflect.setRightClickDelay(delay.getInt());
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            setEnabled(false);
        }
    }
}
