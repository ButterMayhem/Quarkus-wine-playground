package com.example.backend.command.model.wine.request;

import java.util.List;

public class WineRunExeRequest extends WineCommandRequest {
    private final String exeAbsolutePath;

    public WineRunExeRequest(List<String> args, String exeAbsolutePath, String wineEnvironmentName) {
        super(wineEnvironmentName);
        this.exeAbsolutePath = exeAbsolutePath;
    }

    public String getExeAbsolutePath() {
        return exeAbsolutePath;
    }
}
