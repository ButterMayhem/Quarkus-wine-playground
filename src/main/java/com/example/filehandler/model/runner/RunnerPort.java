package com.example.filehandler.model.runner;

import com.example.command.CommandResult;

public interface RunnerPort {
    CommandResult downloadLatestRunner();
}
