package com.example.command.model.wine.template;

public class WineCommandTemplateInternal {
    private WinePrefix winePrefix;

    public WineCommandTemplateInternal(WinePrefix winePrefix) {
        this.winePrefix = winePrefix;
    }

    public WinePrefix getWinePrefix() {
        return winePrefix;
    }

    public void setWinePrefix(WinePrefix winePrefix) {
        this.winePrefix = winePrefix;
    }

}

