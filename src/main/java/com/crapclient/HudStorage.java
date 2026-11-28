package com.crapclient;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.Visuals.HudModule;
import com.crapclient.Visuals.MovableHud;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Persists movable HUD element positions to crapclient/hud.properties. */
public final class HudStorage {

    private static final File FILE = new File("crapclient", "hud.properties");

    private HudStorage() {}

    public static void load() {
        if (!FILE.exists()) return;
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(FILE)) {
            props.load(in);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        for (Module m : ModuleManager.getModules()) {
            if (!(m instanceof MovableHud)) continue;
            String value = props.getProperty(m.getName());
            if (value == null) continue;
            String[] parts = value.split(",");
            if (parts.length != 2) continue;
            try {
                ((MovableHud) m).setPos(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
            } catch (NumberFormatException ignored) {
                // keep default on malformed entry
            }
        }
    }

    public static void save() {
        Properties props = new Properties();
        for (Module m : ModuleManager.getModules()) {
            if (!(m instanceof MovableHud)) continue;
            MovableHud h = (MovableHud) m;
            // only remember elements the user actually moved; others follow their default anchor
            if (h instanceof HudModule && !((HudModule) h).hasCustomPos()) continue;
            props.setProperty(m.getName(), h.getPosX() + "," + h.getPosY());
        }
        try {
            File dir = FILE.getParentFile();
            if (dir != null && !dir.exists()) dir.mkdirs();
            try (FileOutputStream out = new FileOutputStream(FILE)) {
                props.store(out, "CrapClient HUD positions");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
