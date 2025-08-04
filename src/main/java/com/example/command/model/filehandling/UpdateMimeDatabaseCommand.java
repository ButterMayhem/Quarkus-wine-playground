package com.example.command.model.filehandling;

import com.example.command.model.Command;

public class UpdateMimeDatabaseCommand implements Command {
    @Override
    public String getResultCommand() {
        return "update-mime-database" + System.getProperty("user.home") + "/.local/share/mime";
    }
}
