package com.example.backend.command.model.filehandling;

import com.example.backend.command.model.Command;
import com.example.backend.filehandler.model.FileHandler;

public class SetDefaultApplicationCommand implements Command {
    private final FileHandler fileHandler;

    public SetDefaultApplicationCommand(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    @Override
    public String getResultCommand() {
        return "xdg-mime default myapp.desktop " + fileHandler.mimeType();
    }
}
