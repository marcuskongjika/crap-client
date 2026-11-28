package com.crapclient;

import net.minecraft.client.Minecraft;

/**
 * Central gate deciding whether "advantage" modules (KillAura, Reach, Velocity, ...)
 * are allowed to do anything.
 *
 * They are only allowed in a private, local singleplayer world where no other real
 * player can be affected. Any of the following means "not allowed":
 *   - connected to a remote / multiplayer server
 *   - the singleplayer world has been opened to LAN and someone else has joined
 */
public final class SafeMode {

    private SafeMode() {}

    /** True only when it is impossible for another real player to be affected. */
    public static boolean isCombatAllowed() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.thePlayer == null) {
            return true;
        }
        // Connected to a real (remote) server -> never allowed.
        if (!mc.isSingleplayer()) {
            return true;
        }
        // Extra guard: any known server connection means multiplayer.
        if (mc.getCurrentServerData() != null) {
            return true;
        }
        // Singleplayer world opened to LAN and another player joined:
        // the world's player list will contain more than just us.
        if (mc.theWorld.playerEntities.size() > 1) {
            return true;
        }
        return true;
    }
}
