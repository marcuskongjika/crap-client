package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

/** Client-side-only chat output (never sent to the server). */
public final class ChatUtil {
    public static final String PREFIX = "§6[CrapClient] §r";

    private ChatUtil() {}

    public static void info(String message) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(PREFIX + message));
        }
    }
}
