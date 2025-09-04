package com.example.backend.command.model.wine.template;

public class WineCommandTemplateInternal {
    private WinePrefix winePrefix;
    private String wineEnvironmentName;

    public WineCommandTemplateInternal(WinePrefix winePrefix) {
        this.winePrefix = winePrefix;
        this.wineEnvironmentName = winePrefix.getWineEnvironmentName();
    }

    public WinePrefix getWinePrefix() {
        return winePrefix;
    }

    public void setWinePrefix(WinePrefix winePrefix) {
        this.winePrefix = winePrefix;
    }

    public String getWineEnvironmentName() {
        return wineEnvironmentName;
    }

    public void setWineEnvironmentName(String wineEnvironmentName) {
        this.wineEnvironmentName = wineEnvironmentName;
    }
}

