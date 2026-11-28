package com.crapclient.settings;

import java.util.Arrays;
import java.util.List;

/**
 * A cyclable enum-style option backed by a fixed list of string modes,
 * e.g. an ArrayList color mode of {"Static", "Rainbow", "Gradient"}.
 */
public class ModeSetting extends Setting {

    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name);
        this.modes = Arrays.asList(modes);
        int i = this.modes.indexOf(defaultMode);
        this.index = i >= 0 ? i : 0;
    }

    public String getMode() {
        return modes.get(index);
    }

    public boolean is(String mode) {
        return getMode().equalsIgnoreCase(mode);
    }

    public List<String> getModes() {
        return modes;
    }

    public void setMode(String mode) {
        int i = modes.indexOf(mode);
        if (i >= 0) index = i;
    }

    public void cycle() {
        index = (index + 1) % modes.size();
    }

    public void cycleBackward() {
        index = (index - 1 + modes.size()) % modes.size();
    }

    @Override
    public String serialize() {
        return getMode();
    }

    @Override
    public void deserialize(String raw) {
        setMode(raw.trim());
    }
}
