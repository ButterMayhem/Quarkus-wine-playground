package com.example.backend.command.model.wine;

import com.example.backend.command.model.Command;
import com.example.backend.command.model.wine.template.WineCommandTemplateInternal;
import com.example.backend.command.model.wine.template.WinePrefix;

public class CreateWineEnvironmentCommandInternal extends WineCommandTemplateInternal implements Command {
    public CreateWineEnvironmentCommandInternal(WinePrefix winePrefix) {
        super(winePrefix);
    }

    @Override
    public String getResultCommand() {
        return String.format("WINEPREFIX=%s wine wineboot --init", getWinePrefix());
    }
}
