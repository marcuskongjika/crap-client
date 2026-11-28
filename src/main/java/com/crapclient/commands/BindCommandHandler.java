package com.crapclient.commands;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.client.event.GuiScreenEvent.KeyboardInputEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

/**
 * Intercepts chat messages starting with "." before they are sent, and runs them
 * as client commands instead (Forge 1.8.9 has no client chat-send event).
 */
public class BindCommandHandler {

    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onChatKeyTyped(KeyboardInputEvent.Pre event) {
        if (!(mc.currentScreen instanceof GuiChat)) return;
        int key = Keyboard.getEventKey();
        if ((key != Keyboard.KEY_RETURN && key != Keyboard.KEY_NUMPADENTER) || !Keyboard.getEventKeyState()) return;

        GuiTextField input;
        try {
            input = ReflectionHelper.getPrivateValue(GuiChat.class, (GuiChat) mc.currentScreen,
                    "inputField", "field_146415_a");
        } catch (RuntimeException e) {
            e.printStackTrace();
            return;
        }
        String text = input.getText().trim();
        // ".bind ..." is a command; "..." or ". lol" is just chat
        if (text.length() < 2 || text.charAt(0) != '.' || !Character.isLetter(text.charAt(1))) return;

        event.setCanceled(true);
        mc.ingameGUI.getChatGUI().addToSentMessages(text);
        mc.displayGuiScreen(null);
        CommandManager.handle(text);
    }
}
