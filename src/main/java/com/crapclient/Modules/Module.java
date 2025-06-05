package com.crapclient.Modules;

import org.lwjgl.input.Keyboard;

public abstract class Module {
    private String name;
    private int keyBind = Keyboard.KEY_NONE;
    private boolean enabled = false;

    public Module(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getKeyBind() {
        return keyBind;
    }

    public void setKeyBind(int keyBind) {
        this.keyBind = keyBind;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean flag) {
        this.enabled = flag;
    }

    public void toggle() {
        setEnabled(!enabled);
    }
    // Each concrete module should have its own @SubscribeEvent methods
}
