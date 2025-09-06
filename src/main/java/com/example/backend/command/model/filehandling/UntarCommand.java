package com.example.backend.command.model.filehandling;

import com.example.backend.command.model.Command;

import java.nio.file.Path;


public class UntarCommand implements Command {
    private final Path temporaryDownloadFilePath;
    private final Path resultFolderPath;

    public UntarCommand(Path temporaryDownloadFilePath, Path resultFolderPath) {
        this.temporaryDownloadFilePath = temporaryDownloadFilePath;
        this.resultFolderPath = resultFolderPath;
    }

    @Override
    public String getResultCommand() {
        return "mkdir -p " + resultFolderPath + " && tar -xf " + temporaryDownloadFilePath + " -C " + resultFolderPath;
    }
}
