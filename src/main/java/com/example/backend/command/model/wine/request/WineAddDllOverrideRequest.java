package com.example.backend.command.model.wine.request;

public class WineAddDllOverrideRequest extends WineCommandRequest {
    private final String dllOverride;

    public WineAddDllOverrideRequest(String winePrefix, String dllOverride, String wineEnvironmentName) {
        super(wineEnvironmentName, winePrefix);
        this.dllOverride = dllOverride;
    }

    public String getDllOverride() {
        return dllOverride + ";";
    }
}
