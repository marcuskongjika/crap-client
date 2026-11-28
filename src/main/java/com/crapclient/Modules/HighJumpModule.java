package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Jump higher than normal. Singleplayer only. */
public class HighJumpModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting boost = addSetting(new NumberSetting("Boost", 0.4, 0.1, 1.5, 0.1));
    private boolean jumped = false;

    public HighJumpModule() {
        super("HighJump", Category.MOVEMENT);
        setDescription("Jump higher.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        boolean onGround = mc.thePlayer.onGround;
        if (onGround && mc.gameSettings.keyBindJump.isKeyDown() && mc.currentScreen == null && !jumped) {
            mc.thePlayer.motionY += boost.getValue();
            jumped = true;
        } else if (onGround) {
            jumped = false;
        }
    }
}
