package com.example.backend.filehandler.model.runner;

import com.example.backend.command.model.filehandling.RunnerDownloadResult;

public interface RunnerPort {
    RunnerDownloadResult downloadLatestRunner();
}
