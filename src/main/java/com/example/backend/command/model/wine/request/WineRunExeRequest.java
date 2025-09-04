package com.example.backend.command.model.wine.request;

import java.util.List;

public class WineRunExeRequest extends WineCommandRequest {
    private final String exeAbsolutePath;

    public WineRunExeRequest(String winePrefix, List<String> args, String exeAbsolutePath, String wineEnvironmentName) {
        super(wineEnvironmentName, winePrefix);
        this.exeAbsolutePath = exeAbsolutePath;
    }

    public String getExeAbsolutePath() {
        return exeAbsolutePath;
    }
}
