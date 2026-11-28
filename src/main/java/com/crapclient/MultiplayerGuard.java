package com.crapclient;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.util.ChatUtil;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Runs every client tick. Whenever we are not in a safe singleplayer world, any
 * singleplayer-only module that is still enabled gets force-disabled.
 *
 * This is the catch-all: even if a module were somehow enabled before joining a
 * server or before a LAN guest joined, it is switched off the moment we are no
 * longer in a private world.
 */
public class MultiplayerGuard {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        if (SafeMode.isCombatAllowed()) {
            return;
        }

        for (Module m : ModuleManager.getModules()) {
            if (m.isSingleplayerOnly() && m.isEnabled()) {
                m.setEnabled(false);
                ChatUtil.info("§c" + m.getName() + " disabled - singleplayer only.");
            }
        }
    }
}
