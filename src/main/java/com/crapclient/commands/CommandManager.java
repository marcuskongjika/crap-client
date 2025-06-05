package com.crapclient.commands;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public class CommandManager {
    private static final List<Command> commands = new ArrayList<>();

    public static void init() {
        commands.add(new BindCommand());
    }

    public static void handleCommand(String input) {
        if (!input.startsWith(".")) return;

        String[] split = input.substring(1).split(" ");
        String name = split[0];
        String[] args = new String[split.length - 1];
        System.arraycopy(split, 1, args, 0, args.length);

        for (Command command : commands) {
            if (command.getName().equalsIgnoreCase(name)) {
                command.execute(args);
                return;
            }
        }

        Minecraft.getMinecraft().thePlayer.sendChatMessage("§cUnknown command: " + name);
    }
}
