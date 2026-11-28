package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.NumberSetting;
import com.crapclient.util.AimUtil;
import com.crapclient.util.TargetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

/** Smoothly pulls your aim toward the nearest target while you hold left click. Singleplayer only. */
public class ClickAimModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting range = addSetting(new NumberSetting("Range", 5.0, 2.0, 8.0, 0.5));
    private final NumberSetting fov = addSetting(new NumberSetting("FOV", 90, 10, 360, 10));
    private final NumberSetting speed = addSetting(new NumberSetting("Speed", 6, 1, 30, 1));
    private final BooleanSetting pitch = addSetting(new BooleanSetting("Pitch", true));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", true));
    private final BooleanSetting animals = addSetting(new BooleanSetting("Animals", false));

    public ClickAimModule() {
        super("ClickAim", Category.COMBAT);
        setDescription("Aim assist while holding left click.");
        setSingleplayerOnly(true);
    }

    // Per frame, not per tick, so the camera moves smoothly instead of in 20 Hz steps.
    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!Mouse.isButtonDown(0)) return;

        EntityLivingBase target = TargetUtil.find(range.getValue(), fov.getValue(),
                players.getValue(), mobs.getValue(), animals.getValue());
        if (target == null) return;
        float before = mc.thePlayer.rotationPitch;
        AimUtil.aimAt(target, (float) speed.getValue());
        if (!pitch.getValue()) mc.thePlayer.rotationPitch = before; // yaw-only assist
    }
}
