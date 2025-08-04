package com.example.command.model.wine;

import com.example.command.model.Command;
import com.example.command.model.wine.template.WineCommandTemplateInternal;
import com.example.command.model.wine.template.WinePrefix;

import java.util.List;

public class CreateWineEnvironmentCommandInternal extends WineCommandTemplateInternal implements Command {
    public CreateWineEnvironmentCommandInternal(WinePrefix winePrefix, List<String> args) {
        super(winePrefix, args);
    }

    @Override
    public String getResultCommand() {
        return String.format("WINEPREFIX=%s wine wineboot --init", getWinePrefix());
    }
}
