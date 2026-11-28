package com.crapclient.Visuals;

import com.crapclient.ConfigStorage;
import com.crapclient.SafeMode;
import com.crapclient.Theme;
import com.crapclient.Modules.Category;
import com.crapclient.Modules.ClickGuiModule;
import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.ModeSetting;
import com.crapclient.settings.NumberSetting;
import com.crapclient.settings.Setting;
import com.crapclient.util.KeyUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Panel ClickGUI: one draggable panel per category.
 *
 *  - Left-click a module to toggle it, right-click to show its settings and bind.
 *  - Drag a panel by its header; right-click the header to collapse it.
 *  - Scroll over a panel to scroll it; scroll elsewhere to move all panels.
 *  - Ctrl + scroll zooms the whole GUI (also a Scale slider under ClickGUI).
 *  - Just start typing to search modules across every panel.
 *  - Enabled HUD elements are outlined and can be dragged (right-click to reset).
 *
 * Panel positions, scroll and expanded state are static, so they survive reopening.
 */
public class ClickGuiScreen extends GuiScreen {

    private static final int HEADER_H = 17;
    private static final int MODULE_H = 14;
    private static final int SETTING_H = 12;
    private static final int SLIDER_H = 16;
    private static final int SEARCH_H = 16;

    // ---- persistent state ----------------------------------------------------------
    private static final Map<Category, int[]> panelPos = new EnumMap<>(Category.class);
    private static final Map<Category, Boolean> panelOpen = new EnumMap<>(Category.class);
    private static final Map<Category, Float> panelAnim = new EnumMap<>(Category.class);
    private static final Map<Category, Float> panelScroll = new EnumMap<>(Category.class);
    private static final Set<Module> expanded = new HashSet<>();

    // ---- per-open state ------------------------------------------------------------
    private Category draggingPanel;
    private MovableHud draggingHud;
    private int dragOffX, dragOffY;
    private NumberSetting draggingSlider;
    private int sliderX, sliderW;
    private Module listeningBind;
    private String search = "";
    private float openAnim = 0f;
    private long lastFrame;

    private enum Kind { HEADER, MODULE, BOOL, NUMBER, MODE, BIND }

    private static final class Elem {
        final Kind kind;
        final int x, y, w, h;
        final Category category;
        final Module module;
        final Setting setting;

        Elem(Kind kind, int x, int y, int w, int h, Category c, Module m, Setting s) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.category = c;
            this.module = m;
            this.setting = s;
        }

        boolean hover(int mx, int my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    // ---- scaling ----------------------------------------------------------------

    private ClickGuiModule gui() {
        return ModuleManager.get(ClickGuiModule.class);
    }

    private double scale() {
        ClickGuiModule g = gui();
        return g == null ? 1.0 : g.getScale();
    }

    private int panelW() {
        ClickGuiModule g = gui();
        return g == null ? 116 : g.getPanelWidth();
    }

    /** Virtual (pre-scale) screen size. */
    private int vWidth() {
        return (int) (width / scale());
    }

    private int vHeight() {
        return (int) (height / scale());
    }

    private int vx(int realX) {
        return (int) (realX / scale());
    }

    private int vy(int realY) {
        return (int) (realY / scale());
    }

    @Override
    public void initGui() {
        lastFrame = System.nanoTime();
        int pw = panelW();
        int x = 8, y = 26, rowMax = 0;
        for (Category c : Category.values()) {
            if (ModuleManager.getByCategory(c).isEmpty()) continue;
            if (!panelPos.containsKey(c)) {
                if (x + pw > vWidth() - 4) { // wrap onto the next row
                    x = 8;
                    y += rowMax + 10;
                    rowMax = 0;
                }
                panelPos.put(c, new int[]{x, y});
                rowMax = Math.max(rowMax, HEADER_H + ModuleManager.getByCategory(c).size() * MODULE_H);
                x += pw + 6;
            }
            if (!panelOpen.containsKey(c)) panelOpen.put(c, true);
            if (!panelAnim.containsKey(c)) panelAnim.put(c, 1f);
            if (!panelScroll.containsKey(c)) panelScroll.put(c, 0f);
            clampPanel(c);
        }
    }

    // ---- layout -----------------------------------------------------------------

    private boolean matches(Module m) {
        return search.isEmpty() || m.getName().toLowerCase().contains(search.toLowerCase());
    }

    private List<Module> modulesIn(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ModuleManager.getByCategory(c)) {
            if (matches(m)) out.add(m);
        }
        return out;
    }

    /** Content height of a panel when fully open. */
    private int contentHeight(Category c) {
        int h = 0;
        for (Module m : modulesIn(c)) {
            h += MODULE_H;
            if (expanded.contains(m) || !search.isEmpty()) h += settingsHeight(m);
        }
        return h;
    }

    private int settingsHeight(Module m) {
        int h = SETTING_H; // bind row
        for (Setting s : m.getSettings()) h += s instanceof NumberSetting ? SLIDER_H : SETTING_H;
        return h;
    }

    /** Max body height a panel may occupy before it scrolls internally. */
    private int maxBody(Category c) {
        return Math.max(MODULE_H, vHeight() - (panelPos.get(c)[1] + HEADER_H) - 4);
    }

    private float clampScroll(Category c, float s) {
        int over = contentHeight(c) - maxBody(c);
        if (over <= 0) return 0f;
        return Math.max(0f, Math.min(s, over));
    }

    private List<Elem> layout() {
        List<Elem> out = new ArrayList<>();
        int pw = panelW();
        for (Category c : Category.values()) {
            int[] pos = panelPos.get(c);
            if (pos == null) continue;
            List<Module> mods = modulesIn(c);
            out.add(new Elem(Kind.HEADER, pos[0], pos[1], pw, HEADER_H, c, null, null));
            if (panelAnim.get(c) <= 0f || mods.isEmpty()) continue;
            int cy = pos[1] + HEADER_H - Math.round(panelScroll.get(c));
            for (Module m : mods) {
                out.add(new Elem(Kind.MODULE, pos[0], cy, pw, MODULE_H, c, m, null));
                cy += MODULE_H;
                if (!expanded.contains(m) && search.isEmpty()) continue;
                for (Setting s : m.getSettings()) {
                    if (s instanceof BooleanSetting) {
                        out.add(new Elem(Kind.BOOL, pos[0], cy, pw, SETTING_H, c, m, s));
                        cy += SETTING_H;
                    } else if (s instanceof NumberSetting) {
                        out.add(new Elem(Kind.NUMBER, pos[0], cy, pw, SLIDER_H, c, m, s));
                        cy += SLIDER_H;
                    } else if (s instanceof ModeSetting) {
                        out.add(new Elem(Kind.MODE, pos[0], cy, pw, SETTING_H, c, m, s));
                        cy += SETTING_H;
                    }
                }
                out.add(new Elem(Kind.BIND, pos[0], cy, pw, SETTING_H, c, m, null));
                cy += SETTING_H;
            }
        }
        return out;
    }

    /** Visible bottom edge of a panel's (possibly half-collapsed, possibly clipped) body. */
    private int visibleBottom(Category c) {
        int[] pos = panelPos.get(c);
        int body = Math.min(contentHeight(c), maxBody(c));
        return pos[1] + HEADER_H + Math.round(body * panelAnim.get(c));
    }

    private int panelTop(Category c) {
        return panelPos.get(c)[1] + HEADER_H;
    }

    private boolean isVisible(Elem e) {
        if (e.kind == Kind.HEADER) return true;
        return e.y + e.h > panelTop(e.category) && e.y < visibleBottom(e.category) + 0.5f;
    }

    // ---- drawing ----------------------------------------------------------------

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        double sc = scale();
        int mx = vx(mouseX), my = vy(mouseY);

        openAnim = Render2D.approach(openAnim, 1f, 12f, dt);
        for (Category c : panelAnim.keySet()) {
            panelAnim.put(c, Render2D.approach(panelAnim.get(c), panelOpen.get(c) ? 1f : 0f, 16f, dt));
            panelScroll.put(c, clampScroll(c, panelScroll.get(c)));
        }
        updateDrags(mx, my);

        // dim behind the GUI (unscaled, full screen)
        int dim = gui() == null ? 0x70000000 : gui().getDimColor();
        if (dim != 0) Render2D.rect(0, 0, width, height, Theme.fade(dim, openAnim));
        drawHudOutlines(mouseX, mouseY); // HUD outlines are in real screen space

        GlStateManager.pushMatrix();
        GlStateManager.scale(sc, sc, 1);

        drawSearchBar(mx, my);

        List<Elem> elems = layout();
        Elem hovered = null;
        for (Elem e : elems) {
            if (e.hover(mx, my) && isVisible(e)) hovered = e;
        }

        for (Category c : Category.values()) {
            int[] pos = panelPos.get(c);
            if (pos == null || modulesIn(c).isEmpty()) continue;
            int bottom = visibleBottom(c);
            Render2D.rect(pos[0], pos[1] + HEADER_H, pos[0] + panelW(), bottom, Theme.PANEL);
            Render2D.rect(pos[0], bottom, pos[0] + panelW(), bottom + 2, Theme.withAlpha(Theme.getAccent(), 0xA0));
        }

        for (Elem e : elems) {
            if (e.kind == Kind.HEADER) continue;
            scissor(panelPos.get(e.category)[0], panelTop(e.category), panelW(), visibleBottom(e.category) - panelTop(e.category));
            if (isVisible(e)) drawElem(e, e == hovered, mx);
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
        for (Elem e : elems) {
            if (e.kind == Kind.HEADER && modulesIn(e.category) != null && !ModuleManager.getByCategory(e.category).isEmpty()) {
                drawHeader(e, e == hovered);
            }
        }

        drawFooter(hovered, mx, my);
        GlStateManager.popMatrix();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawSearchBar(int mx, int my) {
        int w = Math.min(220, vWidth() - 16);
        int x = (vWidth() - w) / 2, y = 6;
        boolean empty = search.isEmpty();
        Render2D.rect(x, y, x + w, y + SEARCH_H, 0xF01A1A22);
        Render2D.rect(x, y, x + w, y + 1, Theme.getAccent());
        String shown = empty ? "§7Search modules…" : search;
        Render2D.text("§7⚲ ", x + 5, y + 4, Theme.TEXT_DIM);
        Render2D.text(shown, x + 15, y + 4, empty ? Theme.TEXT_DIM : Theme.TEXT);
        if (!empty && (System.currentTimeMillis() / 400) % 2 == 0) {
            int cx = x + 15 + Render2D.width(search) + 1;
            Render2D.rect(cx, y + 3, cx + 1, y + SEARCH_H - 3, Theme.TEXT);
        }
    }

    private void drawHeader(Elem e, boolean hover) {
        int accent = Theme.getAccent(e.category.ordinal() * 300L);
        Render2D.rect(e.x, e.y, e.x + e.w, e.y + e.h, hover ? 0xFF24242E : 0xFF1C1C24);
        Render2D.rect(e.x, e.y, e.x + e.w, e.y + 2, accent);
        Render2D.text(e.category.getDisplayName(), e.x + 6, e.y + 6, Theme.TEXT);
        String sign = panelOpen.get(e.category) ? "–" : "+";
        Render2D.text(sign, e.x + e.w - 9, e.y + 6, Theme.TEXT_DIM);
    }

    private void drawElem(Elem e, boolean hover, int mouseX) {
        Module m = e.module;
        int accent = Theme.getAccent(e.y * 8L);
        switch (e.kind) {
            case MODULE: {
                boolean locked = m.isSingleplayerOnly() && !SafeMode.isCombatAllowed();
                if (m.isEnabled()) {
                    Render2D.rect(e.x, e.y, e.x + e.w, e.y + e.h, Theme.withAlpha(accent, hover ? 0x60 : 0x40));
                    Render2D.rect(e.x, e.y, e.x + 2, e.y + e.h, accent);
                } else if (hover) {
                    Render2D.rect(e.x, e.y, e.x + e.w, e.y + e.h, Theme.ROW_HOVER);
                }
                int color = locked ? 0xFF5A5A66 : m.isEnabled() ? 0xFFFFFFFF : Theme.TEXT_DIM;
                Render2D.text(m.getName(), e.x + 6, e.y + 3, color);
                if (locked) {
                    Render2D.text("SP", e.x + e.w - 6 - Render2D.width("SP"), e.y + 3, 0xFF5A5A66);
                } else {
                    String s = expanded.contains(m) ? "–" : "+";
                    Render2D.text(s, e.x + e.w - 9, e.y + 3, 0xFF5A5A66);
                }
                break;
            }
            case BOOL: {
                BooleanSetting b = (BooleanSetting) e.setting;
                settingBg(e, hover);
                Render2D.text(b.getName(), e.x + 10, e.y + 2, Theme.TEXT_DIM);
                int bx = e.x + e.w - 14, by = e.y + 2;
                Render2D.outline(bx, by, bx + 8, by + 8, b.getValue() ? accent : 0xFF4A4A55);
                if (b.getValue()) Render2D.rect(bx + 2, by + 2, bx + 6, by + 6, accent);
                break;
            }
            case NUMBER: {
                NumberSetting n = (NumberSetting) e.setting;
                settingBg(e, hover);
                Render2D.text(n.getName(), e.x + 10, e.y + 2, Theme.TEXT_DIM);
                String v = format(n);
                Render2D.text(v, e.x + e.w - 6 - Render2D.width(v), e.y + 2, Theme.TEXT);
                int tx = e.x + 10, tw = e.w - 16, ty = e.y + e.h - 4;
                Render2D.rect(tx, ty, tx + tw, ty + 2, 0xFF33333D);
                int fill = (int) Math.round(tw * n.getPercent());
                Render2D.rect(tx, ty, tx + fill, ty + 2, accent);
                Render2D.rect(tx + fill - 1, ty - 1, tx + fill + 1, ty + 3, 0xFFFFFFFF);
                break;
            }
            case MODE: {
                ModeSetting md = (ModeSetting) e.setting;
                settingBg(e, hover);
                Render2D.text(md.getName(), e.x + 10, e.y + 2, Theme.TEXT_DIM);
                String v = md.getMode();
                Render2D.text(v, e.x + e.w - 6 - Render2D.width(v), e.y + 2, accent);
                break;
            }
            case BIND: {
                settingBg(e, hover);
                Render2D.text("Bind", e.x + 10, e.y + 2, Theme.TEXT_DIM);
                String v;
                if (listeningBind == m) {
                    v = (System.currentTimeMillis() / 400) % 2 == 0 ? "press a key" : "";
                } else {
                    v = KeyUtil.keyName(m.getKeyBind());
                }
                Render2D.text(v, e.x + e.w - 6 - Render2D.width(v), e.y + 2,
                        listeningBind == m ? accent : Theme.TEXT);
                break;
            }
            default:
                break;
        }
    }

    private void settingBg(Elem e, boolean hover) {
        Render2D.rect(e.x, e.y, e.x + e.w, e.y + e.h, hover ? 0xFF22222B : 0xFF16161C);
        Render2D.rect(e.x + 4, e.y, e.x + 5, e.y + e.h, 0xFF2E2E38);
    }

    private void drawFooter(Elem hovered, int mx, int my) {
        String text;
        if (listeningBind != null) {
            text = "Press a key for " + listeningBind.getName() + "  ·  Delete = none  ·  Esc = cancel";
        } else if (hovered != null && hovered.module != null && hovered.kind == Kind.MODULE) {
            Module m = hovered.module;
            text = m.getDescription().isEmpty() ? m.getName() : m.getDescription();
            if (m.isSingleplayerOnly()) text += "  §8(singleplayer only)";
        } else {
            text = "§7Left-click toggle · Right-click settings · Ctrl+scroll zoom · type to search";
        }
        int w = Render2D.width(text);
        int x = (vWidth() - w) / 2, y = vHeight() - 13;
        Render2D.rect(x - 6, y - 3, x + w + 6, y + 11, 0xC0000000);
        Render2D.text(text, x, y, Theme.TEXT);

        // hovered-setting tooltip
        if (gui() != null && gui().tooltips() && hovered != null && hovered.setting != null) {
            String tip = settingTip(hovered.setting);
            if (tip != null) {
                int tw = Render2D.width(tip);
                int tx = Math.min(mx + 8, vWidth() - tw - 6), ty = my - 12;
                Render2D.rect(tx - 3, ty - 2, tx + tw + 3, ty + 10, 0xF0000000);
                Render2D.rect(tx - 3, ty - 2, tx - 2, ty + 10, Theme.getAccent());
                Render2D.text(tip, tx, ty, Theme.TEXT);
            }
        }
    }

    private String settingTip(Setting s) {
        if (s.getName().equals("Notify")) return "Chat message when toggled";
        if (s.getName().equals("Drawn")) return "Show in the on-screen list";
        if (s instanceof ModeSetting) return "Click to cycle · right-click back";
        if (s instanceof NumberSetting) return "Drag to adjust";
        return null;
    }

    private void drawHudOutlines(int mouseX, int mouseY) {
        for (Module m : ModuleManager.getModules()) {
            if (!(m instanceof MovableHud) || !m.isEnabled()) continue;
            MovableHud h = (MovableHud) m;
            int x = h.getPosX(), y = h.getPosY();
            boolean hover = h == draggingHud || inside(mouseX, mouseY, x, y, h.getWidth(), h.getHeight());
            int color = hover ? Theme.getAccent() : Theme.withAlpha(Theme.getAccent(), 0x70);
            Render2D.outline(x - 1, y - 1, x + h.getWidth() + 1, y + h.getHeight() + 1, color);
            if (hover) Render2D.text(h.getName(), x, Math.max(0, y - 10), Theme.getAccent());
        }
    }

    // ---- input ------------------------------------------------------------------

    @Override
    protected void mouseClicked(int rawX, int rawY, int button) throws IOException {
        int mouseX = vx(rawX), mouseY = vy(rawY);
        if (listeningBind != null) {
            if (button >= 2) { // bind to a mouse button
                listeningBind.setKeyBind(button - 100);
            }
            listeningBind = null;
            return;
        }
        Elem hit = null;
        for (Elem e : layout()) {
            if (e.hover(mouseX, mouseY) && isVisible(e)) hit = e;
        }
        if (hit == null) {
            MovableHud hud = hudAt(rawX, rawY);
            if (hud != null) {
                if (button == 0) {
                    draggingHud = hud;
                    dragOffX = rawX - hud.getPosX();
                    dragOffY = rawY - hud.getPosY();
                } else if (button == 1 && hud instanceof HudModule) {
                    ((HudModule) hud).resetPos();
                }
            }
            return;
        }

        Module m = hit.module;
        switch (hit.kind) {
            case HEADER:
                if (button == 0) {
                    draggingPanel = hit.category;
                    dragOffX = mouseX - hit.x;
                    dragOffY = mouseY - hit.y;
                } else if (button == 1) {
                    panelOpen.put(hit.category, !panelOpen.get(hit.category));
                }
                break;
            case MODULE:
                if (button == 0) m.toggle();
                else if (button == 1) {
                    if (!expanded.remove(m)) expanded.add(m);
                }
                break;
            case BOOL:
                if (button == 0) ((BooleanSetting) hit.setting).toggle();
                break;
            case NUMBER:
                if (button == 0) {
                    draggingSlider = (NumberSetting) hit.setting;
                    sliderX = hit.x + 10;
                    sliderW = hit.w - 16;
                    updateDrags(mouseX, mouseY);
                }
                break;
            case MODE:
                if (button == 0) ((ModeSetting) hit.setting).cycle();
                else if (button == 1) ((ModeSetting) hit.setting).cycleBackward();
                break;
            case BIND:
                if (button == 0) listeningBind = m;
                else if (button == 1) m.setKeyBind(Keyboard.KEY_NONE);
                break;
            default:
                break;
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        draggingPanel = null;
        draggingHud = null;
        draggingSlider = null;
    }

    private void updateDrags(int mouseX, int mouseY) {
        if (draggingPanel != null) {
            panelPos.put(draggingPanel, new int[]{mouseX - dragOffX, mouseY - dragOffY});
            clampPanel(draggingPanel);
        }
        if (draggingHud != null) {
            // HUD elements live in real (unscaled) screen space; use the raw cursor
            int rx = Mouse.getX() * width / mc.displayWidth;
            int ry = height - Mouse.getY() * height / mc.displayHeight - 1;
            draggingHud.setPos(rx - dragOffX, ry - dragOffY);
        }
        if (draggingSlider != null) {
            draggingSlider.setFromPercent((mouseX - sliderX) / (double) sliderW);
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int dir = wheel > 0 ? 1 : -1;

        if (isCtrlKeyDown() && gui() != null) {
            gui().setScale(gui().getScale() + dir * 0.1);
            return;
        }
        int mx = vx(Mouse.getEventX() * width / mc.displayWidth);
        int my = vy(height - Mouse.getEventY() * height / mc.displayHeight - 1);
        Category over = panelAt(mx, my);
        if (over != null && contentHeight(over) > maxBody(over)) {
            panelScroll.put(over, clampScroll(over, panelScroll.get(over) - dir * 18));
        } else {
            for (int[] pos : panelPos.values()) pos[1] += dir * 16;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (listeningBind != null) {
            if (keyCode == Keyboard.KEY_DELETE || keyCode == Keyboard.KEY_BACK) {
                listeningBind.setKeyBind(Keyboard.KEY_NONE);
            } else if (keyCode != Keyboard.KEY_ESCAPE) {
                listeningBind.setKeyBind(keyCode);
            }
            listeningBind = null;
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if (!search.isEmpty()) {
                search = "";
                return;
            }
            mc.displayGuiScreen(null);
            return;
        }
        ClickGuiModule g = gui();
        if (g != null && keyCode == g.getKeyBind() && keyCode != Keyboard.KEY_NONE && search.isEmpty()) {
            mc.displayGuiScreen(null); // same key closes it
            return;
        }
        if (keyCode == Keyboard.KEY_BACK) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
            return;
        }
        if (typedChar >= ' ' && typedChar != 167) { // printable, not the § color char
            search += typedChar;
            for (Category c : panelScroll.keySet()) panelScroll.put(c, 0f);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        listeningBind = null;
        ConfigStorage.saveAll();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    // ---- helpers ----------------------------------------------------------------

    private void clampPanel(Category c) {
        int[] p = panelPos.get(c);
        p[0] = Math.max(0, Math.min(p[0], vWidth() - panelW()));
        p[1] = Math.max(SEARCH_H + 6, Math.min(p[1], vHeight() - HEADER_H));
    }

    private Category panelAt(int mx, int my) {
        for (Category c : Category.values()) {
            int[] pos = panelPos.get(c);
            if (pos == null || modulesIn(c).isEmpty()) continue;
            if (mx >= pos[0] && mx < pos[0] + panelW() && my >= pos[1] && my < visibleBottom(c)) return c;
        }
        return null;
    }

    private MovableHud hudAt(int rawX, int rawY) {
        for (Module m : ModuleManager.getModules()) {
            if (!(m instanceof MovableHud) || !m.isEnabled()) continue;
            MovableHud h = (MovableHud) m;
            if (inside(rawX, rawY, h.getPosX(), h.getPosY(), h.getWidth(), h.getHeight())) return h;
        }
        return null;
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Scissor a rectangle given in virtual (pre-scale) coordinates. */
    private void scissor(int x, int y, int w, int h) {
        ScaledResolution sr = new ScaledResolution(mc);
        double f = sr.getScaleFactor() * scale();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * f), (int) (mc.displayHeight - (y + h) * f),
                Math.max(0, (int) (w * f)), Math.max(0, (int) (h * f)));
    }

    private static String format(NumberSetting n) {
        if (n.getStep() >= 1) return String.valueOf(n.getInt());
        String s = String.format(java.util.Locale.ROOT, "%.2f", n.getValue());
        return s.contains(".") ? s.replaceAll("0+$", "").replaceAll("\\.$", "") : s;
    }
}
