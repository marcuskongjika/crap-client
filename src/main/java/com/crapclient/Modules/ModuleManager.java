package com.crapclient.Modules;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private static final List<Module> modules = new ArrayList<>();

    public static void add(Module m) {
        modules.add(m);
    }

    public static Module getModuleByName(String name) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    public static List<Module> getModules() {
        return modules;
    }

    public static List<Module> getAll() {
        return modules;
    }
}
