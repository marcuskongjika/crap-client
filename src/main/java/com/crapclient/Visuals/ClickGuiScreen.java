package com.crapclient.Visuals;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.MinecraftForge;

import java.io.IOException;

public class ClickGuiScreen extends GuiScreen {

    private final Minecraft mc = Minecraft.getMinecraft();

    @Override
    public void initGui() {
        // Clear any old buttons
        buttonList.clear();

        int y = 20;
        int id = 0;

        // Create one button per module
        for (Module module : ModuleManager.getModules()) {
            String label = module.getName() + (module.isEnabled() ? " §a[ON]" : " §c[OFF]");
            // x = center − 100, width = 200, height = 20
            buttonList.add(new GuiButton(id, (width / 2) - 100, y, 200, 20, label));
            y += 24;
            id++;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Draw a dark translucent background
        drawDefaultBackground();

        // Let Minecraft draw all buttons, tooltips, etc.
        super.drawScreen(mouseX, mouseY, partialTicks);
    }@Override
    protected void actionPerformed(GuiButton button) throws IOException {
        int idx = button.id;
        if (idx >= 0 && idx < ModuleManager.getModules().size()) {
            Module module = ModuleManager.getModules().get(idx);

            // 1) flip the boolean
            module.toggle();

            // 2) register or unregister on the event bus:
            if (module.isEnabled()) {
                MinecraftForge.EVENT_BUS.register(module);
            } else {
                MinecraftForge.EVENT_BUS.unregister(module);
            }

            // 3) update the button’s text
            button.displayString = module.getName()
                    + (module.isEnabled() ? " §a[ON]" : " §c[OFF]");
        }
    }


    @Override
    public boolean doesGuiPauseGame() {
        return false; // so the world keeps running underneath
    }
}
