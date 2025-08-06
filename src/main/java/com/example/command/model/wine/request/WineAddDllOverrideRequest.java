package com.example.command.model.wine.request;

public class WineAddDllOverrideRequest extends WineCommandRequest {
    private final String dllOverride;

    public WineAddDllOverrideRequest(String winePrefix, String dllOverride) {
        super(winePrefix);
        this.dllOverride = dllOverride;
    }

    public String getDllOverride() {
        return dllOverride + ";";
    }
}
