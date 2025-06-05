package com.crapclient.commands;

public interface Command {
    String getName();
    void execute(String[] args);
}
