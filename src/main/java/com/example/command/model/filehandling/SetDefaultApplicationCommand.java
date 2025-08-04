package com.example.command.model.filehandling;

import com.example.command.model.Command;
import com.example.filehandler.model.FileHandler;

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
