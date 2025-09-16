package com.example.backend.filehandler.model.runner;

import com.example.backend.command.model.filehandling.RunnerDownloadResult;

import java.io.File;

public interface RunnerPort {
    RunnerDownloadResult downloadLatestRunner();

    File getWineExePath(final File rootDirectory);
}
