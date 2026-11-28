package com.crapclient.commands;

import com.crapclient.util.ChatUtil;

import java.util.ArrayList;
import java.util.List;

public class CommandManager {
    public static final String PREFIX = ".";
    private static final List<Command> commands = new ArrayList<>();

    public static void init() {
        if (!commands.isEmpty()) return;
        commands.add(new BindCommand());
        commands.add(new ToggleCommand());
    }

    /** Runs {@code input} if it is a client command. Returns true if it was handled (never send it). */
    public static boolean handle(String input) {
        if (!input.startsWith(PREFIX) || input.length() <= PREFIX.length()) return false;
        String[] split = input.substring(PREFIX.length()).trim().split(" +");
        String name = split[0];
        String[] args = new String[split.length - 1];
        System.arraycopy(split, 1, args, 0, args.length);

        if (name.equalsIgnoreCase("help")) {
            ChatUtil.info("§fCommands:");
            for (Command c : commands) ChatUtil.info("§7  " + c.getUsage());
            return true;
        }
        for (Command command : commands) {
            if (command.getName().equalsIgnoreCase(name)) {
                command.execute(args);
                return true;
            }
        }
        ChatUtil.info("§cUnknown command: " + name + " §7(try .help)");
        return true;
    }
}
