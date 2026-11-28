package com.crapclient.Visuals;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ArrayListRenderer {

    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        ScaledResolution sr = new ScaledResolution(mc);

        // Get all enabled modules, sorted by width descending (for clean right-align)
        List<Module> activeModules = ModuleManager.getModules().stream()
                .filter(Module::isEnabled).filter(m -> !m.getName().equals("Watermark"))
                .sorted(Comparator.comparingInt(m -> -mc.fontRendererObj.getStringWidth(m.getName())))
                .collect(Collectors.toList());

        int y = 2;
        for (Module module : activeModules) {
            String name = module.getName();
            int width = mc.fontRendererObj.getStringWidth(name);
            int x = sr.getScaledWidth() - width - 2; // right-aligned

            mc.fontRendererObj.drawStringWithShadow(name, x, y, 0xFFFFFF);
            y += mc.fontRendererObj.FONT_HEIGHT + 1;
        }
    }
}
