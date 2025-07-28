package com.example.command.model.wine;

import com.example.command.model.Command;

public class IsWinePresentCommand implements Command {
    @Override
    public String getResultCommand() {
        return "wine --version";
    }
}
