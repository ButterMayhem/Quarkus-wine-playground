package com.example.command.model.wine;

import com.example.command.model.Command;

import java.util.List;

public class CreateWineEnvironmentCommand extends WineCommandTemplate implements Command {
    public CreateWineEnvironmentCommand(WinePrefix winePrefix, List<String> args) {
        super(winePrefix, args);
    }

    @Override
    public String getResultCommand() {
        return String.format("WINEPREFIX=%s wine wineboot --init", getWinePrefix());
    }
}
