package com.crapclient.Modules;

import com.crapclient.Visuals.ClickGuiScreen;
import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.ModeSetting;
import com.crapclient.settings.NumberSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

/** Opens the ClickGUI. Its keybind (default Right Shift) can be changed like any other. */
public class ClickGuiModule extends Module {

    private final NumberSetting scale = addSetting(new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.05));
    private final NumberSetting panelWidth = addSetting(new NumberSetting("PanelWidth", 116, 90, 170, 2));
    private final ModeSetting dim = addSetting(new ModeSetting("Dim", "Dim", "None", "Dim", "Dark"));
    private final BooleanSetting tooltips = addSetting(new BooleanSetting("Tooltips", true));

    public ClickGuiModule() {
        super("ClickGUI", Category.CLIENT);
        setDescription("Opens this menu. Change the bind to move it.");
        setKeyBind(Keyboard.KEY_RSHIFT);
        setHidden(true);
    }

    public double getScale() {
        return scale.getValue();
    }

    public void setScale(double v) {
        scale.setValue(v);
    }

    public int getPanelWidth() {
        return panelWidth.getInt();
    }

    public int getDimColor() {
        if (dim.is("None")) return 0;
        return dim.is("Dark") ? 0xC0000000 : 0x70000000;
    }

    public boolean tooltips() {
        return tooltips.getValue();
    }

    @Override
    public void onKeyPressed() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen());
    }

    @Override
    public void setEnabled(boolean flag) {
        // not a toggle
    }
}
