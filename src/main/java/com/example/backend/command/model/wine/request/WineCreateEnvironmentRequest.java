package com.example.backend.command.model.wine.request;

public class WineCreateEnvironmentRequest extends WineCommandRequest {
    private String winePrefix;

    public WineCreateEnvironmentRequest(String winePrefix, String wineEnvironmentName) {
        super(wineEnvironmentName);
        this.winePrefix = winePrefix;
    }

    public String getWinePrefix() {
        return winePrefix;
    }
}
