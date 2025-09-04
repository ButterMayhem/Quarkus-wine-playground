package com.example.backend.command;

import com.example.backend.command.model.Command;

public interface CommandExecutor {
    CommandResult execute(Command command);
}
