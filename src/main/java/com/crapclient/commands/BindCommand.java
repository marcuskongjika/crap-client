package com.crapclient.commands;

import com.crapclient.Modules.ModuleManager;
import com.crapclient.Modules.Module;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

public class BindCommand implements Command {
    @Override
    public String getName() {
        return "bind";
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 2) {
            Minecraft.getMinecraft().thePlayer.sendChatMessage("§cUsage: .bind <module> <key>");
            return;
        }

        String moduleName = args[0];
        String keyName = args[1].toUpperCase();
        int keyCode = Keyboard.getKeyIndex(keyName);

        if (keyCode == Keyboard.KEY_NONE) {
            Minecraft.getMinecraft().thePlayer.sendChatMessage("§cInvalid key: " + keyName);
            return;
        }

        Module module = ModuleManager.getModuleByName(moduleName);
        if (module == null) {
            Minecraft.getMinecraft().thePlayer.sendChatMessage("§cUnknown module: " + moduleName);
            return;
        }

        module.setKeyBind(keyCode);
        Minecraft.getMinecraft().thePlayer.sendChatMessage("§aBound " + moduleName + " to " + keyName);
    }
}
