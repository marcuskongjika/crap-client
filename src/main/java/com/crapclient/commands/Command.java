package com.crapclient.commands;

public interface Command {
    String getName();

    String getUsage();

    void execute(String[] args);
}
