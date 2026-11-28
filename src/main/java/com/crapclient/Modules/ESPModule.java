package com.crapclient.Modules;

import com.crapclient.Theme;
import com.crapclient.Visuals.Render3D;
import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.ModeSetting;
import com.crapclient.util.TargetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Boxes around living entities, visible through walls. Singleplayer only. */
public class ESPModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ModeSetting shape = addSetting(new ModeSetting("Shape", "Outline", "Outline", "Filled", "Both"));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", true));
    private final BooleanSetting animals = addSetting(new BooleanSetting("Animals", true));

    public ESPModule() {
        super("ESP", Category.RENDER);
        setDescription("Highlights entities through walls.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (!isEnabled() || mc.theWorld == null) return;
        Render3D.begin();
        for (Entity e : mc.theWorld.loadedEntityList) {
            if (!TargetUtil.isValid(e, players.getValue(), mobs.getValue(), animals.getValue())) continue;
            float pt = event.partialTicks;
            double x = interp(e.lastTickPosX, e.posX, pt);
            double y = interp(e.lastTickPosY, e.posY, pt);
            double z = interp(e.lastTickPosZ, e.posZ, pt);
            double w = e.width / 2.0;
            AxisAlignedBB box = new AxisAlignedBB(x - w, y, z - w, x + w, y + e.height, z + w);
            int color = colorFor((EntityLivingBase) e);
            if (!shape.is("Filled")) Render3D.boxOutline(box, Theme.withAlpha(color, 0xFF), 1.5f);
            if (!shape.is("Outline")) Render3D.boxFilled(box, Theme.withAlpha(color, 0x40));
        }
        Render3D.end();
    }

    private int colorFor(EntityLivingBase e) {
        float ratio = Math.max(0f, Math.min(1f, e.getHealth() / e.getMaxHealth()));
        // red (low) -> green (full)
        return Theme.lerpColor(0xFFFF4040, 0xFF40FF60, ratio);
    }

    private static double interp(double prev, double now, float pt) {
        return prev + (now - prev) * pt;
    }
}
