package com.example.command.model.wine;

import com.example.command.model.Command;
import com.example.command.model.wine.template.WineCommandTemplateInternal;
import com.example.command.model.wine.template.WinePrefix;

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
