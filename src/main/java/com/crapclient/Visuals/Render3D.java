package com.crapclient.Visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

/**
 * World-space drawing for ESP / tracers / ore boxes. All coordinates are absolute
 * world coordinates; the viewer offset is subtracted here. Call {@link #begin()}
 * once, draw, then {@link #end()} — the GL state is fully restored.
 */
public final class Render3D {

    private static final Minecraft mc = Minecraft.getMinecraft();

    private Render3D() {}

    public static double viewX() { return mc.getRenderManager().viewerPosX; }
    public static double viewY() { return mc.getRenderManager().viewerPosY; }
    public static double viewZ() { return mc.getRenderManager().viewerPosZ; }

    public static void begin() {
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
    }

    public static void end() {
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(1.0f);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }

    private static float[] rgba(int argb) {
        return new float[]{
                ((argb >> 16) & 0xFF) / 255f,
                ((argb >> 8) & 0xFF) / 255f,
                (argb & 0xFF) / 255f,
                ((argb >>> 24) & 0xFF) / 255f};
    }

    /** Outline of a unit block at absolute (x,y,z). */
    public static void blockOutline(double x, double y, double z, int color, float width) {
        boxOutline(new AxisAlignedBB(x, y, z, x + 1, y + 1, z + 1), color, width);
    }

    /** Outline of an absolute-coordinate bounding box. */
    public static void boxOutline(AxisAlignedBB box, int color, float width) {
        float[] c = rgba(color);
        double x1 = box.minX - viewX(), y1 = box.minY - viewY(), z1 = box.minZ - viewZ();
        double x2 = box.maxX - viewX(), y2 = box.maxY - viewY(), z2 = box.maxZ - viewZ();
        GL11.glLineWidth(width);
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        double[][] edges = {
                {x1, y1, z1, x2, y1, z1}, {x2, y1, z1, x2, y1, z2}, {x2, y1, z2, x1, y1, z2}, {x1, y1, z2, x1, y1, z1},
                {x1, y2, z1, x2, y2, z1}, {x2, y2, z1, x2, y2, z2}, {x2, y2, z2, x1, y2, z2}, {x1, y2, z2, x1, y2, z1},
                {x1, y1, z1, x1, y2, z1}, {x2, y1, z1, x2, y2, z1}, {x2, y1, z2, x2, y2, z2}, {x1, y1, z2, x1, y2, z2}
        };
        for (double[] e : edges) {
            wr.pos(e[0], e[1], e[2]).color(c[0], c[1], c[2], c[3]).endVertex();
            wr.pos(e[3], e[4], e[5]).color(c[0], c[1], c[2], c[3]).endVertex();
        }
        tess.draw();
    }

    /** Filled, semi-transparent box (for ESP fill). */
    public static void boxFilled(AxisAlignedBB box, int color) {
        float[] c = rgba(color);
        double x1 = box.minX - viewX(), y1 = box.minY - viewY(), z1 = box.minZ - viewZ();
        double x2 = box.maxX - viewX(), y2 = box.maxY - viewY(), z2 = box.maxZ - viewZ();
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        double[][] faces = {
                {x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1},
                {x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2},
                {x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2},
                {x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1},
                {x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1},
                {x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2}
        };
        for (double[] f : faces) {
            for (int i = 0; i < 12; i += 3) {
                wr.pos(f[i], f[i + 1], f[i + 2]).color(c[0], c[1], c[2], c[3]).endVertex();
            }
        }
        tess.draw();
    }

    /**
     * Line from the player's eye to an absolute point (for tracers). The eye in
     * view space is (0, eyeHeight, 0) because the view origin is the player's
     * interpolated position.
     */
    public static void line(double x, double y, double z, int color, float width) {
        float[] c = rgba(color);
        double sy = mc.thePlayer.getEyeHeight();
        GL11.glLineWidth(width);
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        wr.pos(0, sy, 0).color(c[0], c[1], c[2], c[3]).endVertex();
        wr.pos(x - viewX(), y - viewY(), z - viewZ()).color(c[0], c[1], c[2], c[3]).endVertex();
        tess.draw();
    }
}
