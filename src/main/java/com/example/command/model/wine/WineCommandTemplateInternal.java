package com.example.command.model.wine;

import com.example.command.model.Command;

import java.util.List;

public class WineCommandTemplateInternal implements Command {
    private WinePrefix winePrefix;
    private List<String> args;

    public WineCommandTemplateInternal(WinePrefix winePrefix, List<String> args) {
        this.winePrefix = winePrefix;
        this.args = args;
    }

    public WinePrefix getWinePrefix() {
        return winePrefix;
    }

    public void setWinePrefix(WinePrefix winePrefix) {
        this.winePrefix = winePrefix;
    }

    public List<String> getArgs() {
        return args;
    }

    public void setArgs(List<String> args) {
        this.args = args;
    }

    @Override
    public String getResultCommand() {
        return String.format("WINEPREFIX=%s wine wineboot --init", getWinePrefix());
    }
}

