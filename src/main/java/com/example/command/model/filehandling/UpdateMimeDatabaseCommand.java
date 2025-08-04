package com.example.command.model.filehandling;

import com.example.command.model.Command;

import java.nio.file.Path;

public class UpdateMimeDatabaseCommand implements Command {
    @Override
    public String getResultCommand() {
        return "update-mime-database" + Path.of(System.getProperty("user.home"), ".local/share/mime");
    }
}
