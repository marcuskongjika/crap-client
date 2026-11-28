package com.crapclient.commands;

import com.crapclient.Modules.Module;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.util.ChatUtil;

/** .toggle <module> */
public class ToggleCommand implements Command {
    @Override
    public String getName() {
        return "toggle";
    }

    @Override
    public String getUsage() {
        return ".toggle <module>";
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 1) {
            ChatUtil.info("§cUsage: " + getUsage());
            return;
        }
        Module m = ModuleManager.getModuleByName(args[0]);
        if (m == null) {
            ChatUtil.info("§cUnknown module: " + args[0]);
            return;
        }
        m.onKeyPressed();
    }
}
