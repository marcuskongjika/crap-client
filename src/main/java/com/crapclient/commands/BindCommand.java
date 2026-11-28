package com.crapclient.commands;

import com.crapclient.BindStorage;
import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.util.ChatUtil;
import com.crapclient.util.KeyUtil;
import org.lwjgl.input.Keyboard;

/** .bind <module> <key|none> */
public class BindCommand implements Command {
    @Override
    public String getName() {
        return "bind";
    }

    @Override
    public String getUsage() {
        return ".bind <module> <key|none>";
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 2) {
            ChatUtil.info("§cUsage: " + getUsage());
            return;
        }
        Module module = ModuleManager.getModuleByName(args[0]);
        if (module == null) {
            ChatUtil.info("§cUnknown module: " + args[0]);
            return;
        }
        String keyName = args[1].toUpperCase();
        int keyCode = keyName.equals("NONE") ? Keyboard.KEY_NONE : Keyboard.getKeyIndex(keyName);
        if (keyCode == Keyboard.KEY_NONE && !keyName.equals("NONE")) {
            ChatUtil.info("§cUnknown key: " + keyName);
            return;
        }
        module.setKeyBind(keyCode);
        BindStorage.save();
        ChatUtil.info("§aBound §f" + module.getName() + " §ato §f" + KeyUtil.keyName(keyCode));
    }
}
