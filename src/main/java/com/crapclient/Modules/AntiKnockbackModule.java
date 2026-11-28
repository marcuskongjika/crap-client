package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Scales knockback instead of removing it (see Velocity for 0%). Only acts on the
 * tick you get hit, so normal movement is untouched. Singleplayer only.
 */
public class AntiKnockbackModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting horizontal = addSetting(new NumberSetting("Horizontal", 0.4, 0.0, 1.0, 0.05));
    private final NumberSetting vertical = addSetting(new NumberSetting("Vertical", 1.0, 0.0, 1.0, 0.05));

    public AntiKnockbackModule() {
        super("AntiKnockback", Category.COMBAT);
        setDescription("Reduces knockback by a percentage.");
        setSingleplayerOnly(true);
    }

    // START: the hit packets have been applied, but the player hasn't moved with them yet.
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null) return;
        if (mc.thePlayer.maxHurtTime > 0 && mc.thePlayer.hurtTime == mc.thePlayer.maxHurtTime) {
            mc.thePlayer.motionX *= horizontal.getValue();
            mc.thePlayer.motionZ *= horizontal.getValue();
            if (mc.thePlayer.motionY > 0) mc.thePlayer.motionY *= vertical.getValue();
        }
    }
}
