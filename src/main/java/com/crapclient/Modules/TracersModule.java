package com.crapclient.Modules;

import com.crapclient.Theme;
import com.crapclient.Visuals.Render3D;
import com.crapclient.settings.BooleanSetting;
import com.crapclient.util.TargetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Draws lines from you to nearby entities. Singleplayer only. */
public class TracersModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", true));
    private final BooleanSetting animals = addSetting(new BooleanSetting("Animals", false));

    public TracersModule() {
        super("Tracers", Category.RENDER);
        setDescription("Lines pointing to nearby entities.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (!isEnabled() || mc.theWorld == null || mc.thePlayer == null) return;
        Render3D.begin();
        int i = 0;
        for (Entity e : mc.theWorld.loadedEntityList) {
            if (!TargetUtil.isValid(e, players.getValue(), mobs.getValue(), animals.getValue())) continue;
            float pt = event.partialTicks;
            Render3D.line(e.lastTickPosX + (e.posX - e.lastTickPosX) * pt,
                    e.lastTickPosY + (e.posY - e.lastTickPosY) * pt + e.height / 2,
                    e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt,
                    Theme.getAccent(i++ * 60L), 1.2f);
        }
        Render3D.end();
    }
}
