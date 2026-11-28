package com.crapclient.Modules;

import com.crapclient.util.LocalServer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Fly through blocks. Vanilla resets {@code noClip} at the start of every player
 * tick, so we set it again in LivingUpdateEvent, which fires after that reset but
 * before movement, on both our client player and its integrated-server copy (so
 * the server doesn't rubber-band us back). Includes flight. Singleplayer only.
 */
public class NoClipModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public NoClipModule() {
        super("NoClip", Category.MOVEMENT);
        setDescription("Fly through blocks.");
        setSingleplayerOnly(true);
    }

    @Override
    protected void onEnable() {
        LocalServer.setServerFlight(true);
    }

    @Override
    protected void onDisable() {
        if (mc.thePlayer != null) {
            mc.thePlayer.noClip = mc.thePlayer.isSpectator();
            if (!mc.thePlayer.capabilities.isCreativeMode && !mc.thePlayer.isSpectator()) {
                mc.thePlayer.capabilities.allowFlying = false;
                mc.thePlayer.capabilities.isFlying = false;
                mc.thePlayer.sendPlayerAbilities();
            }
        }
        LocalServer.setServerFlight(false);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (!mc.thePlayer.capabilities.isFlying) {
            mc.thePlayer.capabilities.allowFlying = true;
            mc.thePlayer.capabilities.isFlying = true;
            mc.thePlayer.sendPlayerAbilities();
            LocalServer.setServerFlight(true);
        }
    }

    // Fires on both the client and the integrated-server thread.
    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!isEnabled()) return;
        Entity e = event.entityLiving;
        if (e == mc.thePlayer || LocalServer.isHostPlayer(e)) {
            e.noClip = true;
            e.onGround = false;
        }
    }
}
