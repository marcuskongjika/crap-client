package com.crapclient.Visuals;

import com.crapclient.Modules.Category;
import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.MinecraftForge;
import com.crapclient.Theme;

import java.io.IOException;
import java.util.*;

/**
 * Modern Tab GUI with category tabs and module toggles.
 * Uses custom drawn buttons, supports dragging to reposition, and allows multiple categories to be expanded simultaneously.
 */
public class TabGuiScreen extends GuiScreen {
    // Per‑category positions (default spread horizontally)
    private final Map<Category, int[]> catPos = new HashMap<>();

    // Drag handling for individual category panels
    private Category draggingCategory = null;
    private int dragStartMouseX, dragStartMouseY;
    private int dragStartPanelX, dragStartPanelY;

    // Which categories are expanded (multiple can be open)
    private final Set<Category> expanded = new HashSet<>();

    // Simple custom button representation
    private static class CustomButton {
        final int id;
        final int x, y, w, h;
        final String label;
        CustomButton(int id, int x, int y, int w, int h, String label) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
        }
        boolean contains(int mx, int my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    private final List<CustomButton> buttons = new ArrayList<>();
    private final Map<Integer, Category> categoryButtons = new HashMap<>();
    private final Map<Integer, Module> moduleButtons = new HashMap<>();

    @Override
    public void initGui() {
        buttons.clear();
        categoryButtons.clear();
        moduleButtons.clear();

        int id = 0;
        int btnW = 140; // thinner buttons
        int btnH = 20;
        // No global y, each category has its own position
        for (Category cat : Category.values()) {
            // Determine base position for this category panel
            int[] pos = catPos.computeIfAbsent(cat, c -> new int[]{20 + c.ordinal() * 220, 20});
            int baseX = pos[0];
            int baseY = pos[1];
            String catLabel = (expanded.contains(cat) ? "- " : "+ ") + cat.getDisplayName();
            buttons.add(new CustomButton(id, baseX, baseY, btnW, btnH, catLabel));
            categoryButtons.put(id, cat);
            id++;
            int nextY = baseY + btnH + 4;
            if (expanded.contains(cat)) {
                for (Module m : ModuleManager.getModules()) {
                    if (m.getCategory() != cat) continue;
                    String modLabel = m.getName() + (m.isEnabled() ? " §a[ON]" : " §c[OFF]");
                    buttons.add(new CustomButton(id, baseX + 10, nextY, btnW - 10, btnH, modLabel));
                    moduleButtons.put(id, m);
                    id++;
                    nextY += btnH + 4;
                }
            }
        }
    }

    private void handleButtonPress(int id) {
        if (categoryButtons.containsKey(id)) {
            Category cat = categoryButtons.get(id);
            if (expanded.contains(cat)) {
                expanded.remove(cat);
            } else {
                expanded.add(cat);
            }
            initGui();
            return;
        }
        if (moduleButtons.containsKey(id)) {
            Module m = moduleButtons.get(id);
            m.toggle();
            if (m.isEnabled()) {
                MinecraftForge.EVENT_BUS.register(m);
            } else {
                MinecraftForge.EVENT_BUS.unregister(m);
            }
            initGui();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        // Left‑click: handle button actions
        if (mouseButton == 0) {
            for (CustomButton btn : buttons) {
                if (btn.contains(mouseX, mouseY)) {
                    handleButtonPress(btn.id);
                    return;
                }
            }
        }
        // Right‑click on a category panel: start dragging that panel
        if (mouseButton == 1 || mouseButton == 2) {
            for (Category cat : Category.values()) {
                int[] pos = catPos.get(cat);
                if (pos == null) continue;
                int baseX = pos[0];
                int baseY = pos[1];
                int btnW = 140; // thinner buttons
                int btnH = 20;
                int height = btnH;
                if (expanded.contains(cat)) {
                    // count modules in this category
                    long count = ModuleManager.getModules().stream()
                            .filter(m -> m.getCategory() == cat)
                            .count();
                    height += (int) ((btnH + 4) * count);
                }
                if (mouseX >= baseX && mouseX <= baseX + btnW && mouseY >= baseY && mouseY <= baseY + height) {
                    draggingCategory = cat;
                    dragStartMouseX = mouseX;
                    dragStartMouseY = mouseY;
                    dragStartPanelX = baseX;
                    dragStartPanelY = baseY;
                    break;
                }
            }
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        if (draggingCategory != null) {
            int newX = dragStartPanelX + (mouseX - dragStartMouseX);
            int newY = dragStartPanelY + (mouseY - dragStartMouseY);
            catPos.put(draggingCategory, new int[]{newX, newY});
            initGui();
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        draggingCategory = null;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        for (CustomButton btn : buttons) {
            boolean hover = btn.contains(mouseX, mouseY);
            // Use a rainbow color for each button based on its id for an RGB effect
            int bgColor = Theme.rainbow(btn.id * 200L);
            int bg = (bgColor & 0x00FFFFFF) | 0x77000000; // set alpha to 0x77
            // Slightly darken when hovered
            if (hover) bg = (bg & 0xFF000000) | ((bg & 0x00FFFFFF) / 2);
            drawRect(btn.x, btn.y, btn.x + btn.w, btn.y + btn.h, bg);
            int txtColor = 0xFFFFFFFF;
            int txtX = btn.x + (btn.w - fontRendererObj.getStringWidth(btn.label)) / 2;
            int txtY = btn.y + (btn.h - 9) / 2; // approximate vertical centering
            fontRendererObj.drawString(btn.label, txtX, txtY, txtColor);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
