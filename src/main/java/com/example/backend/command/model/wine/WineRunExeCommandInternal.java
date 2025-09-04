package com.example.backend.command.model.wine;

import com.example.backend.command.model.Command;
import com.example.backend.command.model.wine.template.WineCommandTemplateInternal;
import com.example.backend.command.model.wine.template.WinePrefix;

public class WineRunExeCommandInternal extends WineCommandTemplateInternal implements Command {
    private final String absoluteExePath;

    public WineRunExeCommandInternal(WinePrefix winePrefix, String absoluteExePath) {
        super(winePrefix);
        this.absoluteExePath = absoluteExePath;
    }

    @Override
    public String getResultCommand() {
        return String.format("WINEPREFIX=%s wine %s", this.getWinePrefix(), this.absoluteExePath);
    }
}
