package com.crapclient.Modules;

import com.crapclient.util.LocalServer;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Prevents fall damage. Fall damage is decided by the (integrated) server, so we
 * cancel the server-side fall event for our own player. Resetting the client's
 * fallDistance, as before, had no effect. Singleplayer only.
 */
public class NoFallModule extends Module {

    public NoFallModule() {
        super("NoFall", Category.MOVEMENT);
        setDescription("Prevents fall damage.");
        setSingleplayerOnly(true);
    }

    // Fires on the integrated server thread.
    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (isEnabled() && LocalServer.isHostPlayer(event.entity)) {
            event.setCanceled(true);
        }
    }
}
