package com.crapclient.Modules;

import com.crapclient.Theme;
import com.crapclient.Visuals.Render3D;
import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;

/** Draws a trail showing where you have walked. Client-side only. */
public class BreadcrumbsModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting length = addSetting(new NumberSetting("Points", 200, 20, 1000, 20));
    private final Deque<double[]> trail = new ArrayDeque<>();

    public BreadcrumbsModule() {
        super("Breadcrumbs", Category.RENDER);
        setDescription("Leaves a trail behind you.");
    }

    @Override
    protected void onDisable() {
        trail.clear();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        double[] last = trail.peekLast();
        double x = mc.thePlayer.posX, y = mc.thePlayer.getEntityBoundingBox().minY, z = mc.thePlayer.posZ;
        if (last == null || dist2(last, x, y, z) > 0.02) {
            trail.addLast(new double[]{x, y, z});
            while (trail.size() > length.getInt()) trail.pollFirst();
        }
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (!isEnabled() || trail.size() < 2) return;
        Render3D.begin();
        GL11.glLineWidth(1.5f);
        float[] c = {((Theme.getAccent() >> 16) & 0xFF) / 255f,
                ((Theme.getAccent() >> 8) & 0xFF) / 255f, (Theme.getAccent() & 0xFF) / 255f};
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (double[] p : trail) {
            wr.pos(p[0] - Render3D.viewX(), p[1] - Render3D.viewY(), p[2] - Render3D.viewZ())
                    .color(c[0], c[1], c[2], 0.8f).endVertex();
        }
        tess.draw();
        GlStateManager.color(1f, 1f, 1f, 1f);
        Render3D.end();
    }

    private static double dist2(double[] a, double x, double y, double z) {
        double dx = a[0] - x, dy = a[1] - y, dz = a[2] - z;
        return dx * dx + dy * dy + dz * dz;
    }
}
