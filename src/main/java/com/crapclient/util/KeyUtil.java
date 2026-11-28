package com.crapclient.util;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Helpers for simulating "held" keybinds without fighting vanilla input handling. */
public final class KeyUtil {

    private KeyUtil() {}

    /** Force a keybind's pressed state. Unbound keys (code 0) are ignored: every unbound bind shares code 0. */
    public static void setHeld(KeyBinding key, boolean held) {
        int code = key.getKeyCode();
        if (code == 0) return;
        KeyBinding.setKeyBindState(code, held);
    }

    /** Put a keybind back to whatever the physical key/button is actually doing. */
    public static void restore(KeyBinding key) {
        int code = key.getKeyCode();
        if (code == 0) return;
        KeyBinding.setKeyBindState(code, isPhysicallyDown(code));
    }

    public static boolean isPhysicallyDown(int code) {
        if (code == 0) return false;
        if (code < 0) return Mouse.isButtonDown(code + 100);
        return code < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(code);
    }

    public static String keyName(int code) {
        if (code == 0) return "None";
        if (code < 0) return "Mouse" + (code + 100);
        String n = Keyboard.getKeyName(code);
        return n != null ? n : ("#" + code);
    }
}
