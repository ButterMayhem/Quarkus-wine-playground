package com.example.backend.filehandler.model.runner;

import com.example.backend.command.CommandResult;

public interface RunnerPort {
    CommandResult downloadLatestRunner();
}
