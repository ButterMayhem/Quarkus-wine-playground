package com.example.command.model.wine;

import com.example.command.model.Command;
import com.example.command.model.WineCommandTemplate;

public class CreateWineEnvironmentCommand extends WineCommandTemplate implements Command {
    public CreateWineEnvironmentCommand() {
    }

    public CreateWineEnvironmentCommand(WineCommandTemplate template) {
        super(template.getWinePrefix(), template.getArgs());
    }

    @Override
    public String getResultCommand() {
        return String.format("WINEPREFIX=%s wine wineboot --init", getWinePrefix());
    }
}
