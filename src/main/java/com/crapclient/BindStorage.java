package com.crapclient;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/**
 * Persists each module's keybind to a small properties file so binds survive restarts.
 * Stored relative to the game directory under crapclient/binds.properties.
 */
public final class BindStorage {

    private static final File FILE = new File("crapclient", "binds.properties");

    private BindStorage() {}

    /** Load saved binds onto the registered modules. Safe to call once at init. */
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
            String value = props.getProperty(m.getName());
            if (value == null) continue;
            try {
                m.setKeyBind(Integer.parseInt(value.trim()));
            } catch (NumberFormatException ignored) {
                // corrupt entry -> leave the module's default bind
            }
        }
    }

    /** Write current binds to disk. Call whenever a bind changes. */
    public static void save() {
        Properties props = new Properties();
        for (Module m : ModuleManager.getModules()) {
            props.setProperty(m.getName(), Integer.toString(m.getKeyBind()));
        }
        try {
            File dir = FILE.getParentFile();
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }
            try (FileOutputStream out = new FileOutputStream(FILE)) {
                props.store(out, "CrapClient keybinds");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
