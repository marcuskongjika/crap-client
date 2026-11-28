package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Lets you walk straight up blocks instead of jumping. Singleplayer only. */
public class StepModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting height = addSetting(new NumberSetting("Height", 1.0, 0.5, 2.0, 0.5));
    private float original = 0.5f;

    public StepModule() {
        super("Step", Category.MOVEMENT);
        setDescription("Step up full blocks automatically.");
        setSingleplayerOnly(true);
    }

    @Override
    protected void onEnable() {
        if (mc.thePlayer != null) original = mc.thePlayer.stepHeight;
    }

    @Override
    protected void onDisable() {
        if (mc.thePlayer != null) mc.thePlayer.stepHeight = original;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (isEnabled()) {
            mc.thePlayer.stepHeight = (float) height.getValue();
        }
    }

    @Override
    public String getSuffix() {
        return height.getValue() + "";
    }
}
