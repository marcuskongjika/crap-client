package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.integrated.IntegratedServer;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Access to the in-process (singleplayer) server. Only ever touches the host
 * player, and only when an integrated server is actually running.
 */
public final class LocalServer {

    private LocalServer() {}

    /** True if {@code e} is the server-side copy of our own player on the integrated server. */
    public static boolean isHostPlayer(Entity e) {
        if (!(e instanceof EntityPlayerMP)) return false;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer local = mc.thePlayer;
        if (local == null || mc.getIntegratedServer() == null) return false;
        return e.getUniqueID().equals(local.getUniqueID());
    }

    /** Run {@code action} on the server thread against our own server-side player. */
    public static void withHostPlayer(Consumer<EntityPlayerMP> action) {
        Minecraft mc = Minecraft.getMinecraft();
        final IntegratedServer server = mc.getIntegratedServer();
        if (server == null || mc.thePlayer == null) return;
        final UUID id = mc.thePlayer.getUniqueID();
        server.addScheduledTask(() -> {
            EntityPlayerMP p = server.getConfigurationManager().getPlayerByUUID(id);
            if (p != null) action.accept(p);
        });
    }

    /** Let the server-side player fly (no "flying is not enabled" kick, no fall damage). */
    public static void setServerFlight(boolean allow) {
        withHostPlayer(p -> {
            if (allow) {
                p.capabilities.allowFlying = true;
            } else if (!p.capabilities.isCreativeMode && !p.isSpectator()) {
                p.capabilities.allowFlying = false;
                p.capabilities.isFlying = false;
            }
            p.fallDistance = 0.0f;
        });
    }
}
