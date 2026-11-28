package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.ModeSetting;
import net.minecraft.client.Minecraft;

/**
 * Sends a chat message or command when you press a chosen key. Pick the message
 * from a preset list and bind this module to the key you want to use for it.
 */
public class MacrosModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final BooleanSetting enabledWhileTyping = addSetting(new BooleanSetting("WhileTyping", false));
    private final ModeSetting message = addSetting(new ModeSetting("Message",
            "/spawn", "/spawn", "/home", "gg", "gl hf", "/msg"));

    public MacrosModule() {
        super("Macros", Category.MISC);
        setDescription("Sends a preset message on your keybind.");
    }

    @Override
    public void onKeyPressed() {
        // Act as a hotkey rather than a toggle: fire the macro immediately.
        if (mc.thePlayer == null) return;
        if (!enabledWhileTyping.getValue() && mc.currentScreen != null) return;
        mc.thePlayer.sendChatMessage(message.getMode());
    }

    @Override
    public void setEnabled(boolean flag) {
        // hotkey module, not a toggle
    }
}
