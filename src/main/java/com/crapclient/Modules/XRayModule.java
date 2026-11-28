package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ore ESP: outlines ores through walls. The area around you is scanned a few
 * slices per tick (so there is no lag spike) and drawn in a single batch.
 * Singleplayer only.
 */
public class XRayModule extends Module {

    private static final int SLICES_PER_TICK = 6;
    private static final int MAX_BOXES = 4000;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting radius = addSetting(new NumberSetting("Radius", 24, 8, 48, 4));

    private final Map<Block, Integer> ores = new HashMap<>();

    // scan state
    private List<long[]> found = new ArrayList<>();   // {x, y, z, color} of the finished scan
    private List<long[]> building = new ArrayList<>();
    private int scanX, originX, originY, originZ, scanR;
    private boolean scanning = false;

    public XRayModule() {
        super("XRay", Category.RENDER);
        setDescription("Highlights ores through walls.");
        setSingleplayerOnly(true);
        ores.put(Blocks.diamond_ore, 0xFF55FFFF);
        ores.put(Blocks.emerald_ore, 0xFF55FF55);
        ores.put(Blocks.gold_ore, 0xFFFFD700);
        ores.put(Blocks.iron_ore, 0xFFD8AF93);
        ores.put(Blocks.lapis_ore, 0xFF3355FF);
        ores.put(Blocks.redstone_ore, 0xFFFF3333);
        ores.put(Blocks.lit_redstone_ore, 0xFFFF3333);
        ores.put(Blocks.coal_ore, 0xFF444444);
        ores.put(Blocks.quartz_ore, 0xFFEEEEEE);
    }

    @Override
    protected void onDisable() {
        found = new ArrayList<>();
        building = new ArrayList<>();
        scanning = false;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;

        if (!scanning) {
            scanR = radius.getInt();
            originX = (int) Math.floor(mc.thePlayer.posX);
            originY = (int) Math.floor(mc.thePlayer.posY);
            originZ = (int) Math.floor(mc.thePlayer.posZ);
            scanX = -scanR;
            building = new ArrayList<>();
            scanning = true;
        }

        int minY = Math.max(0, originY - scanR);
        int maxY = Math.min(255, originY + scanR);
        for (int s = 0; s < SLICES_PER_TICK && scanX <= scanR; s++, scanX++) {
            int x = originX + scanX;
            for (int z = originZ - scanR; z <= originZ + scanR; z++) {
                for (int y = minY; y <= maxY; y++) {
                    Block b = mc.theWorld.getBlockState(new BlockPos(x, y, z)).getBlock();
                    Integer color = ores.get(b);
                    if (color != null && building.size() < MAX_BOXES) {
                        building.add(new long[]{x, y, z, color});
                    }
                }
            }
        }
        if (scanX > scanR) {
            found = building; // swap in the finished scan
            scanning = false;
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!isEnabled() || found.isEmpty()) return;
        double vx = mc.getRenderManager().viewerPosX;
        double vy = mc.getRenderManager().viewerPosY;
        double vz = mc.getRenderManager().viewerPosZ;

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glLineWidth(1.5f);

        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        for (long[] o : found) {
            int c = (int) o[3];
            float r = ((c >> 16) & 0xFF) / 255f, g = ((c >> 8) & 0xFF) / 255f, b = (c & 0xFF) / 255f;
            box(wr, o[0] - vx, o[1] - vy, o[2] - vz, r, g, b);
        }
        tess.draw();

        GL11.glLineWidth(1.0f);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }

    private static void box(WorldRenderer wr, double x, double y, double z, float r, float g, float b) {
        double X = x + 1, Y = y + 1, Z = z + 1;
        double[][] edges = {
                {x, y, z, X, y, z}, {X, y, z, X, y, Z}, {X, y, Z, x, y, Z}, {x, y, Z, x, y, z},
                {x, Y, z, X, Y, z}, {X, Y, z, X, Y, Z}, {X, Y, Z, x, Y, Z}, {x, Y, Z, x, Y, z},
                {x, y, z, x, Y, z}, {X, y, z, X, Y, z}, {X, y, Z, X, Y, Z}, {x, y, Z, x, Y, Z}
        };
        for (double[] e : edges) {
            wr.pos(e[0], e[1], e[2]).color(r, g, b, 0.9f).endVertex();
            wr.pos(e[3], e[4], e[5]).color(r, g, b, 0.9f).endVertex();
        }
    }
}
