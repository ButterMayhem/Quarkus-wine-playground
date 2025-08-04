package com.example.command.model.wine.template;

import java.util.List;

public class WineCommandTemplateInternal {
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
}

