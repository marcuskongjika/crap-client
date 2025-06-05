// src/main/java/com/crapclient/commands/BindCommandHandler.java
package com.crapclient.commands;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.GuiScreenEvent.KeyboardInputEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.lang.reflect.Field;

public class BindCommandHandler {

    private final Minecraft mc = Minecraft.getMinecraft();

    /**
     * Each time any key is typed in any GUI, Forge fires KeyboardInputEvent.Pre.
     * We check if the current screen is GuiChat and Enter was just pressed.
     * If the chat text starts with ".bind ", we cancel the event, extract the arguments,
     * set the bind on the appropriate Module, and clear the chat box so nothing is sent.
     */
    @SubscribeEvent
    public void onChatKeyTyped(KeyboardInputEvent.Pre event) {
        // Only care if the active screen is the chat GUI
        if (!(mc.currentScreen instanceof GuiChat)) {
            return;
        }

        // Which key?  If it's not RETURN or the key was not just pressed down, ignore
        int key = Keyboard.getEventKey();
        boolean isDown = Keyboard.getEventKeyState();
        if (key != Keyboard.KEY_RETURN || !isDown) {
            return;
        }

        GuiChat chatGui = (GuiChat) mc.currentScreen;

        try {
            // Using reflection to grab the protected 'inputField' from GuiChat
            Field inputFieldField = GuiChat.class.getDeclaredField("inputField");
            inputFieldField.setAccessible(true);
            GuiTextField inputField = (GuiTextField) inputFieldField.get(chatGui);

            String text = inputField.getText();
            if (!text.startsWith(".bind ")) {
                return; // not a bind command → let vanilla send it
            }

            // Cancel vanilla send: clear the chat field and cancel the event
            inputField.setText("");
            event.setCanceled(true);

            // Parse ".bind <moduleName> <keyName>"
            String[] parts = text.split("\\s+");
            if (parts.length != 3) {
                mc.thePlayer.addChatMessage(new ChatComponentText("§cUsage: .bind <moduleName> <keyName>"));
                return;
            }

            String moduleName = parts[1];
            String keyName    = parts[2].toUpperCase();
            int keyCode       = Keyboard.getKeyIndex(keyName);

            if (keyCode == Keyboard.KEY_NONE) {
                mc.thePlayer.addChatMessage(new ChatComponentText("§cUnknown key: " + keyName));
                return;
            }

            Module m = ModuleManager.getModuleByName(moduleName);
            if (m == null) {
                mc.thePlayer.addChatMessage(new ChatComponentText("§cModule not found: " + moduleName));
                return;
            }

            // Everything valid: set the new bind on that module
            m.setKeyBind(keyCode);
            mc.thePlayer.addChatMessage(new ChatComponentText(
                    "§aBound §f" + moduleName + " §ato <" + keyName + ">"));

        } catch (NoSuchFieldException | IllegalAccessException ex) {
            ex.printStackTrace();
        }
    }
}
