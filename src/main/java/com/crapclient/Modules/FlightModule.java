package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.LocalServer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Creative-style flight with adjustable speed. Also tells the integrated server we
 * may fly, so there's no fall damage on landing and no flying kick. Singleplayer only.
 */
public class FlightModule extends Module {
    private static final float DEFAULT_FLY_SPEED = 0.05f;
    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting speed = addSetting(new NumberSetting("Speed", 1.5, 0.1, 5.0, 0.1));

    public FlightModule() {
        super("Flight", Category.MOVEMENT);
        setDescription("Fly like in creative, with adjustable speed.");
        setSingleplayerOnly(true);
    }

    @Override
    public String getSuffix() {
        return speed.getValue() + "x";
    }

    @Override
    protected void onEnable() {
        LocalServer.setServerFlight(true);
    }

    @Override
    protected void onDisable() {
        if (mc.thePlayer == null) return;
        mc.thePlayer.capabilities.setFlySpeed(DEFAULT_FLY_SPEED);
        // keep creative/spectator flight working
        if (!mc.thePlayer.capabilities.isCreativeMode && !mc.thePlayer.isSpectator()) {
            mc.thePlayer.capabilities.allowFlying = false;
            mc.thePlayer.capabilities.isFlying = false;
            mc.thePlayer.sendPlayerAbilities();
        }
        LocalServer.setServerFlight(false);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) return;
        if (!mc.thePlayer.capabilities.isFlying) {
            mc.thePlayer.capabilities.allowFlying = true;
            mc.thePlayer.capabilities.isFlying = true;
            mc.thePlayer.sendPlayerAbilities();
            LocalServer.setServerFlight(true); // e.g. after respawn or dimension change
        }
        mc.thePlayer.capabilities.setFlySpeed((float) (DEFAULT_FLY_SPEED * speed.getValue()));
    }
}
