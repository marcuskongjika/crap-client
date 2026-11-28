package com.crapclient;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.settings.Setting;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/**
 * Persists module settings and enabled state to crapclient/config.properties, and
 * coordinates saving/loading binds and HUD positions too.
 *
 * Singleplayer-only modules always start disabled: their saved state is ignored,
 * so nothing comes back on when you next join a server.
 */
public final class ConfigStorage {

    private static final File FILE = new File("crapclient", "config.properties");

    private ConfigStorage() {}

    public static void loadAll() {
        load();
        BindStorage.load();
        HudStorage.load();
    }

    public static void saveAll() {
        save();
        BindStorage.save();
        HudStorage.save();
    }

    private static void load() {
        if (!FILE.exists()) return;
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(FILE)) {
            props.load(in);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        for (Module m : ModuleManager.getModules()) {
            for (Setting s : m.getSettings()) {
                String v = props.getProperty(m.getName() + "." + s.getName());
                if (v != null) s.deserialize(v);
            }
            String enabled = props.getProperty(m.getName() + ".enabled");
            if (enabled != null && !m.isSingleplayerOnly()) {
                m.setEnabled(Boolean.parseBoolean(enabled.trim()));
            }
        }
    }

    private static void save() {
        Properties props = new Properties();
        for (Module m : ModuleManager.getModules()) {
            for (Setting s : m.getSettings()) {
                props.setProperty(m.getName() + "." + s.getName(), s.serialize());
            }
            if (!m.isSingleplayerOnly()) {
                props.setProperty(m.getName() + ".enabled", Boolean.toString(m.isEnabled()));
            }
        }
        try {
            File dir = FILE.getParentFile();
            if (dir != null && !dir.exists()) dir.mkdirs();
            try (FileOutputStream out = new FileOutputStream(FILE)) {
                props.store(out, "CrapClient settings");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
