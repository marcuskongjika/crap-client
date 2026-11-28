package com.crapclient.Modules;

import com.crapclient.Visuals.Render3D;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Boxes around dropped items. Singleplayer only. */
public class ItemESPModule extends Module {

    private static final int COLOR = 0xFFFFC14E;
    private final Minecraft mc = Minecraft.getMinecraft();

    public ItemESPModule() {
        super("ItemESP", Category.RENDER);
        setDescription("Highlights dropped items.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (!isEnabled() || mc.theWorld == null) return;
        Render3D.begin();
        for (Entity e : mc.theWorld.loadedEntityList) {
            if (!(e instanceof EntityItem)) continue;
            float pt = event.partialTicks;
            double x = e.lastTickPosX + (e.posX - e.lastTickPosX) * pt;
            double y = e.lastTickPosY + (e.posY - e.lastTickPosY) * pt;
            double z = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt;
            double w = 0.2;
            Render3D.boxOutline(new AxisAlignedBB(x - w, y, z - w, x + w, y + 0.5, z + w), COLOR, 1.3f);
        }
        Render3D.end();
    }
}
