package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.text.SimpleDateFormat;
import java.util.Date;

/** Chat timestamps, and repeated messages collapsed into one line with a (xN) counter. */
public class BetterChatModule extends Module {

    // GuiNewChat replaces earlier lines that share a non-zero id; stay clear of vanilla's ids
    private static final int BASE_ID = 0x0C4A7000;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final BooleanSetting timestamps = addSetting(new BooleanSetting("Timestamps", true));
    private final BooleanSetting compact = addSetting(new BooleanSetting("Compact", true));
    private final SimpleDateFormat clock = new SimpleDateFormat("HH:mm");

    private String lastText = null;
    private int repeat = 0;
    private int lineId = BASE_ID;

    public BetterChatModule() {
        super("BetterChat", Category.MISC);
        setDescription("Timestamps and stacked duplicate messages.");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onChat(ClientChatReceivedEvent event) {
        if (!isEnabled() || event.isCanceled() || event.type == 2 || event.message == null) return; // 2 = action bar
        if (!timestamps.getValue() && !compact.getValue()) return;

        String text = event.message.getUnformattedText();
        if (compact.getValue() && text.equals(lastText)) {
            repeat++;
        } else {
            lastText = text;
            repeat = 1;
            lineId = lineId >= BASE_ID + 4096 ? BASE_ID : lineId + 1;
        }

        IChatComponent line = new ChatComponentText("");
        if (timestamps.getValue()) {
            ChatComponentText ts = new ChatComponentText("[" + clock.format(new Date()) + "] ");
            ts.getChatStyle().setColor(EnumChatFormatting.DARK_GRAY);
            line.appendSibling(ts);
        }
        line.appendSibling(event.message);
        if (repeat > 1) {
            ChatComponentText count = new ChatComponentText(" (x" + repeat + ")");
            count.getChatStyle().setColor(EnumChatFormatting.GRAY);
            line.appendSibling(count);
        }

        event.setCanceled(true);
        if (compact.getValue()) {
            mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(line, lineId);
        } else {
            mc.ingameGUI.getChatGUI().printChatMessage(line);
        }
    }
}
