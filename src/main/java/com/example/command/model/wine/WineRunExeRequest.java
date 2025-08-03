package com.example.command.model.wine;

import com.example.command.model.WineCommandRequest;

import java.util.List;

public class WineRunExeRequest extends WineCommandRequest {
    private String exeAbsolutePath;

    public WineRunExeRequest(String winePrefix, List<String> args, String exeAbsolutePath) {
        super(winePrefix, args);
        this.exeAbsolutePath = exeAbsolutePath;
    }

    public String getExeAbsolutePath() {
        return exeAbsolutePath;
    }
}
