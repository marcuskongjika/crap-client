package com.crapclient.Visuals;

import com.crapclient.Theme;
import com.crapclient.settings.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Movable text HUD: FPS, coordinates, facing direction, speed and clock. */
public class InfoHudModule extends HudModule {

    private static final int LINE_H = 10;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final BooleanSetting fps = addSetting(new BooleanSetting("FPS", true));
    private final BooleanSetting coords = addSetting(new BooleanSetting("Coords", true));
    private final BooleanSetting direction = addSetting(new BooleanSetting("Direction", true));
    private final BooleanSetting speed = addSetting(new BooleanSetting("Speed", false));
    private final BooleanSetting time = addSetting(new BooleanSetting("Time", false));
    private final BooleanSetting background = addSetting(new BooleanSetting("Background", false));

    private final SimpleDateFormat clock = new SimpleDateFormat("HH:mm:ss");

    public InfoHudModule() {
        super("HUD");
        setDescription("FPS, coordinates, facing, speed and clock.");
        setEnabled(true);
    }

    // under the watermark, clear of the chat in the bottom-left
    @Override
    protected int defaultX() {
        return 2;
    }

    @Override
    protected int defaultY() {
        return 18;
    }

    @Override
    public int getWidth() {
        int w = 40;
        for (String[] line : lines()) {
            w = Math.max(w, Render2D.width(line[0] + " " + line[1]));
        }
        return w + 4;
    }

    @Override
    public int getHeight() {
        return Math.max(1, lines().size()) * LINE_H + 2;
    }

    /** {label, value} pairs. */
    private List<String[]> lines() {
        List<String[]> lines = new ArrayList<>();
        if (fps.getValue()) lines.add(new String[]{"FPS", String.valueOf(Minecraft.getDebugFPS())});
        if (mc.thePlayer != null) {
            if (coords.getValue()) {
                lines.add(new String[]{"XYZ", String.format("%.1f / %.1f / %.1f",
                        mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ)});
            }
            if (direction.getValue()) lines.add(new String[]{"Facing", facing()});
            if (speed.getValue()) {
                double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                double dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                lines.add(new String[]{"Speed", String.format("%.2f m/s", Math.sqrt(dx * dx + dz * dz) * 20)});
            }
        }
        if (time.getValue()) lines.add(new String[]{"Time", clock.format(new Date())});
        return lines;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (!shouldRender()) return;
        List<String[]> lines = lines();
        if (lines.isEmpty()) return;
        int x = getPosX();
        int y = getPosY();
        if (background.getValue()) {
            Render2D.rect(x, y, x + getWidth(), y + getHeight(), 0x90000000);
        }
        float ty = y + 2;
        for (String[] line : lines) {
            Render2D.text(line[0], x + 2, ty, Theme.getAccent((long) ty * 20));
            Render2D.text(line[1], x + 2 + Render2D.width(line[0] + " "), ty, Theme.TEXT);
            ty += LINE_H;
        }
    }

    private String facing() {
        double yaw = ((mc.thePlayer.rotationYaw % 360) + 360) % 360;
        String[] dirs = {"South (+Z)", "South-West", "West (-X)", "North-West",
                "North (-Z)", "North-East", "East (+X)", "South-East"};
        return dirs[(int) ((yaw + 22.5) / 45) & 7];
    }
}
