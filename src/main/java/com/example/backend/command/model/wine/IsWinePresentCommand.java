package com.example.backend.command.model.wine;

import com.example.backend.command.model.Command;

public class IsWinePresentCommand implements Command {
    @Override
    public String getResultCommand() {
        return "wine --version";
    }
}
