package com.example.command;

import com.example.command.model.Command;

public interface CommandExecutor {
    CommandResult execute(Command command);
}
