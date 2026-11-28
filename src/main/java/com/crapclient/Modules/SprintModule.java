package com.crapclient.Modules;

import com.crapclient.util.KeyUtil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Toggle-sprint: holds the sprint keybind for you, so vanilla still decides when
 * sprinting is actually possible (moving forward, not sneaking, enough food...).
 */
public class SprintModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public SprintModule() {
        super("Sprint", Category.MOVEMENT);
        setDescription("Always sprint when moving forward.");
    }

    @Override
    protected void onDisable() {
        KeyUtil.restore(mc.gameSettings.keyBindSprint);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (mc.gameSettings.keyBindSprint.getKeyCode() != 0) {
            KeyUtil.setHeld(mc.gameSettings.keyBindSprint, true);
        } else if (mc.thePlayer.movementInput.moveForward > 0 && !mc.thePlayer.isSneaking()
                && !mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isUsingItem()
                && (mc.thePlayer.getFoodStats().getFoodLevel() > 6 || mc.thePlayer.capabilities.allowFlying)) {
            mc.thePlayer.setSprinting(true); // sprint key unbound: fall back to the same checks
        }
    }
}
