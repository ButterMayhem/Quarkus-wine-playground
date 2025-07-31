package com.example.command.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WineCommandTemplate {
    @JsonProperty(required = true)
    private String winePrefix;

    private String[] args;

    public WineCommandTemplate() {
    }

    public WineCommandTemplate(String winePrefix, String[] args) {
        this.winePrefix = winePrefix;
        this.args = args;
    }

    public String getWinePrefix() {
        return winePrefix;
    }


    public void setWinePrefix(String winePrefix) {
        this.winePrefix = winePrefix;
    }

    public String[] getArgs() {
        return args;
    }

    public void setArgs(String[] args) {
        this.args = args;
    }
}
