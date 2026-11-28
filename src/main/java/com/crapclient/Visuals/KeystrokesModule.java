package com.crapclient.Visuals;

import com.crapclient.Theme;
import com.crapclient.settings.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

import java.util.ArrayDeque;
import java.util.Deque;

/** Movable WASD + mouse overlay with fading key highlights and live CPS. */
public class KeystrokesModule extends HudModule {

    private static final int K = 18;   // key size
    private static final int GAP = 2;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final BooleanSetting spacebar = addSetting(new BooleanSetting("Spacebar", true));
    private final BooleanSetting showCps = addSetting(new BooleanSetting("CPS", true));

    // W A S D LMB RMB SPACE
    private final float[] glow = new float[7];
    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();
    private long lastFrame = System.nanoTime();

    public KeystrokesModule() {
        super("Keystrokes");
        setDescription("WASD and mouse-button overlay.");
    }

    @Override
    protected int defaultX() {
        return new ScaledResolution(mc).getScaledWidth() - getWidth() - 4;
    }

    @Override
    protected int defaultY() {
        return new ScaledResolution(mc).getScaledHeight() - getHeight() - 4;
    }

    @Override
    public int getWidth() {
        return K * 3 + GAP * 2;
    }

    @Override
    public int getHeight() {
        return K * 3 + GAP * 2 + (spacebar.getValue() ? 10 + GAP : 0);
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        if (event.button == 0) leftClicks.addLast(System.currentTimeMillis());
        if (event.button == 1) rightClicks.addLast(System.currentTimeMillis());
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        if (!shouldRender()) return;

        int x = getPosX();
        int y = getPosY();
        int wide = (getWidth() - GAP) / 2;
        boolean inGame = mc.currentScreen == null;

        key(0, x + K + GAP, y, K, K, mc.gameSettings.keyBindForward.isKeyDown(), "W", dt);
        key(1, x, y + K + GAP, K, K, mc.gameSettings.keyBindLeft.isKeyDown(), "A", dt);
        key(2, x + K + GAP, y + K + GAP, K, K, mc.gameSettings.keyBindBack.isKeyDown(), "S", dt);
        key(3, x + (K + GAP) * 2, y + K + GAP, K, K, mc.gameSettings.keyBindRight.isKeyDown(), "D", dt);
        int my = y + (K + GAP) * 2;
        key(4, x, my, wide, K, inGame && Mouse.isButtonDown(0), mouseLabel("LMB", leftClicks), dt);
        key(5, x + wide + GAP, my, getWidth() - wide - GAP, K, inGame && Mouse.isButtonDown(1),
                mouseLabel("RMB", rightClicks), dt);
        if (spacebar.getValue()) {
            key(6, x, my + K + GAP, getWidth(), 10, mc.gameSettings.keyBindJump.isKeyDown(), null, dt);
        }
    }

    private String mouseLabel(String name, Deque<Long> clicks) {
        long cutoff = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) clicks.pollFirst();
        return showCps.getValue() ? clicks.size() + " CPS" : name;
    }

    private void key(int idx, int x, int y, int w, int h, boolean pressed, String label, float dt) {
        glow[idx] = Render2D.approach(glow[idx], pressed ? 1f : 0f, pressed ? 30f : 10f, dt);
        float g = glow[idx];
        int bg = Theme.lerpColor(0x90000000, Theme.withAlpha(Theme.getAccent(idx * 150L), 0xD0), g);
        Render2D.rect(x, y, x + w, y + h, bg);
        if (label == null) {
            // spacebar: a thin bar instead of text
            int bar = Theme.lerpColor(0xFFBBBBBB, 0xFFFFFFFF, g);
            Render2D.rect(x + w / 2 - 10, y + h / 2 - 1, x + w / 2 + 10, y + h / 2, bar);
            return;
        }
        int fg = Theme.lerpColor(Theme.TEXT, 0xFFFFFFFF, g);
        Render2D.text(label, x + (w - Render2D.width(label)) / 2f, y + (h - 8) / 2f, fg);
    }
}
