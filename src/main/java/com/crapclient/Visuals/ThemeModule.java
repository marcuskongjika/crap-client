package com.crapclient.Visuals;

import com.crapclient.Theme;
import com.crapclient.Modules.Category;
import com.crapclient.Modules.Module;
import com.crapclient.settings.ModeSetting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Client accent color, applied globally through {@link Theme}. Always active. */
public class ThemeModule extends Module {

    private final ModeSetting accent = addSetting(new ModeSetting(
            "Accent", "Violet", "Violet", "Blue", "Aqua", "Green", "Red", "Pink", "Orange", "Rainbow"));

    public ThemeModule() {
        super("Theme", Category.CLIENT);
        setDescription("Global accent color for the GUI and HUD.");
        setHidden(true);
        setEnabled(true);
    }

    @Override
    public void setEnabled(boolean flag) {
        super.setEnabled(true); // a theme is always applied; toggling it made no sense
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) apply();
    }

    public void apply() {
        String mode = accent.getMode();
        if (mode.equals("Rainbow")) {
            Theme.setRainbowAccent();
            return;
        }
        switch (mode) {
            case "Blue":   Theme.setAccent(0xFF4C8DFF); break;
            case "Aqua":   Theme.setAccent(0xFF31C6FF); break;
            case "Green":  Theme.setAccent(0xFF3FD67A); break;
            case "Red":    Theme.setAccent(0xFFFF5555); break;
            case "Pink":   Theme.setAccent(0xFFFF6FD8); break;
            case "Orange": Theme.setAccent(0xFFFFA500); break;
            default:       Theme.setAccent(0xFF8A6CFF); break;
        }
    }
}
