package com.crapclient.Modules;

import com.crapclient.settings.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Replaces your own name in incoming chat with a placeholder, for screenshots and
 * streaming. Client-side only — it rewrites what you see, never what is sent, so
 * other players still see your real name.
 */
public class NameProtectModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ModeSetting replacement =
            addSetting(new ModeSetting("As", "You", "You", "Player", "***", "Me"));

    public NameProtectModule() {
        super("NameProtect", Category.MISC);
        setDescription("Hides your own name in your chat.");
    }

    // HIGH so it runs before BetterChat; if it rewrites a line, BetterChat skips the canceled event.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onChat(ClientChatReceivedEvent event) {
        if (!isEnabled() || event.isCanceled() || event.message == null || mc.thePlayer == null) return;
        String self = mc.thePlayer.getName();
        if (self.isEmpty()) return;
        String text = event.message.getFormattedText();
        if (!text.contains(self)) return;
        event.message = new ChatComponentText(text.replace(self, replacement.getMode()));
    }
}
