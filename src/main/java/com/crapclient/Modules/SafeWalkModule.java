package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Stops you walking off edges, as if sneaking. Singleplayer only. */
public class SafeWalkModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public SafeWalkModule() {
        super("SafeWalk", Category.MOVEMENT);
        setDescription("Don't fall off block edges.");
        setSingleplayerOnly(true);
    }

    // Vanilla only applies the edge check while the player is sneaking and on ground.
    // Forcing sneak during movement in onLivingUpdate keeps you from walking off.
    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        if (!isEnabled() || event.player != mc.thePlayer) return;
        if (event.phase == TickEvent.Phase.START && mc.thePlayer.onGround) {
            sneaking = mc.thePlayer.isSneaking();
            mc.thePlayer.setSneaking(true);
        } else if (event.phase == TickEvent.Phase.END) {
            mc.thePlayer.setSneaking(sneaking);
        }
    }

    private boolean sneaking;
}
