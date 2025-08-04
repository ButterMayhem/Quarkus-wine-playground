package com.example.command.model.wine;

import com.example.command.model.Command;
import com.example.command.model.wine.template.WineCommandTemplate;
import com.example.command.model.wine.template.WinePrefix;

import java.util.List;

public class WineRunExeCommand extends WineCommandTemplate implements Command {
    private final String absoluteExePath;

    public WineRunExeCommand(WinePrefix winePrefix, List<String> args, String absoluteExePath) {
        super(winePrefix, args);
        this.absoluteExePath = absoluteExePath;
    }

    @Override
    public String getResultCommand() {
        return String.format("WINEPREFIX=%s wine %s", this.getWinePrefix(), this.absoluteExePath);
    }
}
