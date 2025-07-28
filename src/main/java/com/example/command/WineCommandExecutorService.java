package com.example.command;

import com.example.command.model.Command;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class WineCommandExecutorService {
    @Inject
    CommandExecutor commandExecutor;

    public CommandResult execute(Command command) {
        return commandExecutor.execute(command);
    }
}
