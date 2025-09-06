package com.example.backend.command.model.wine.request;

public class WineAddDllOverrideRequest extends WineCommandRequest {
    private final String dllOverride;
    private final String dllName;

    public WineAddDllOverrideRequest(String dllName, String dllOverride, String winePrefix,
                                     String wineEnvironmentName) {
        super(wineEnvironmentName, winePrefix);
        this.dllOverride = dllOverride;
        this.dllName = dllName;
    }

    public String getDllOverride() {
        return dllOverride;
    }

    public String getDllName() {
        return dllName;
    }
}
