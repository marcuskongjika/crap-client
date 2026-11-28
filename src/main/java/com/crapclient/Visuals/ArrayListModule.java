package com.crapclient.Visuals;

import com.crapclient.Theme;
import com.crapclient.Modules.Category;
import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.ModeSetting;
import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * List of enabled modules, longest first. Modules slide in/out and the rows below
 * glide into place, instead of the list jumping each toggle. Can be anchored to any
 * corner, show each module's active setting as a suffix, and hides modules whose
 * own "Drawn" option is off.
 */
public class ArrayListModule extends Module {

    private static final int ROW_H = 11;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ModeSetting colorMode =
            addSetting(new ModeSetting("Color", "Rainbow", "Static", "Rainbow", "Gradient"));
    private final ModeSetting position =
            addSetting(new ModeSetting("Position", "TopRight", "TopRight", "TopLeft", "BottomRight", "BottomLeft"));
    private final NumberSetting spread =
            addSetting(new NumberSetting("Spread", 4, 1, 10, 1));
    private final BooleanSetting suffix =
            addSetting(new BooleanSetting("Suffix", true));
    private final BooleanSetting background =
            addSetting(new BooleanSetting("Background", true));
    private final BooleanSetting animate =
            addSetting(new BooleanSetting("Animate", true));

    private final Map<Module, Float> progress = new HashMap<>();
    private long lastFrame = System.nanoTime();

    public ArrayListModule() {
        super("ArrayList", Category.RENDER);
        setDescription("On-screen list of enabled modules.");
        setHidden(true);
        setEnabled(true);
    }

    private String label(Module m) {
        String s = suffix.getValue() ? m.getSuffix() : null;
        return s == null ? m.getName() : m.getName() + " §7" + s;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        if (!isEnabled() || mc.gameSettings.showDebugInfo || mc.gameSettings.hideGUI) return;

        // advance animations
        for (Module m : ModuleManager.getModules()) {
            if (m.isHidden() || !m.isDrawn()) {
                progress.remove(m);
                continue;
            }
            float target = m.isEnabled() ? 1f : 0f;
            float cur = progress.containsKey(m) ? progress.get(m) : 0f;
            float next = animate.getValue() ? Render2D.approach(cur, target, 14f, dt) : target;
            if (next <= 0f && target == 0f) progress.remove(m);
            else progress.put(m, next);
        }

        List<Module> rows = new ArrayList<>(progress.keySet());
        rows.sort(Comparator.<Module>comparingInt(m -> -Render2D.width(label(m)))
                .thenComparing(Module::getName));

        ScaledResolution sr = new ScaledResolution(mc);
        int screenW = sr.getScaledWidth();
        int screenH = sr.getScaledHeight();
        boolean right = position.is("TopRight") || position.is("BottomRight");
        boolean bottom = position.is("BottomRight") || position.is("BottomLeft");
        int count = Math.max(1, rows.size());

        float y = bottom ? screenH - ROW_H - 2 : 2;
        int index = 0;
        for (Module m : rows) {
            float p = progress.get(m);
            String text = label(m);
            int w = Render2D.width(text);
            int color = Theme.fade(rowColor(index, count), p);

            float x;
            if (right) {
                x = screenW - w - 4 + (1f - p) * (w + 8); // slide out to the right edge
                if (background.getValue()) Render2D.rect(x - 3, y, screenW, y + ROW_H, Theme.fade(0x90000000, p));
                Render2D.rect(screenW - 1, y, screenW, y + ROW_H, color);
            } else {
                x = 2 - (1f - p) * (w + 8); // slide out to the left edge
                if (background.getValue()) Render2D.rect(0, y, x + w + 3, y + ROW_H, Theme.fade(0x90000000, p));
                Render2D.rect(0, y, 1, y + ROW_H, color);
            }
            if (p > 0.3f) Render2D.text(text, x, y + 2, color);

            y += (bottom ? -ROW_H : ROW_H) * p;
            index++;
        }
    }

    private int rowColor(int index, int count) {
        if (colorMode.is("Static")) {
            return Theme.getAccent(index * 120L);
        }
        if (colorMode.is("Rainbow")) {
            return Theme.rainbow((long) (index * spread.getValue() * 60));
        }
        float t = count <= 1 ? 0f : (float) index / (count - 1);
        return Theme.lerpColor(Theme.getAccent(), 0xFF31C6FF, t);
    }
}
