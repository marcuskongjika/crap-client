package com.crapclient.Modules;

import com.crapclient.util.KeyUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Holds the forward key for you. */
public class AutoWalkModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public AutoWalkModule() {
        super("AutoWalk", Category.MOVEMENT);
        setDescription("Automatically walks forward.");
    }

    @Override
    protected void onDisable() {
        KeyUtil.restore(mc.gameSettings.keyBindForward);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (mc.currentScreen == null) {
            KeyUtil.setHeld(mc.gameSettings.keyBindForward, true);
        }
    }
}
