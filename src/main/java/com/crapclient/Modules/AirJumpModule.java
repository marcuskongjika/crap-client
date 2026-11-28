package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Jump again in mid-air every time you press jump. Singleplayer only. */
public class AirJumpModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean wasDown = false;

    public AirJumpModule() {
        super("AirJump", Category.MOVEMENT);
        setDescription("Jump again while in mid-air.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        boolean down = mc.currentScreen == null && mc.gameSettings.keyBindJump.isKeyDown();
        if (down && !wasDown && !mc.thePlayer.onGround && !mc.thePlayer.capabilities.isFlying
                && !mc.thePlayer.isInWater() && !mc.thePlayer.isInLava()) {
            mc.thePlayer.jump();
        }
        wasDown = down;
    }
}
