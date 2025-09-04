package com.example.backend.command.model.wine.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Objects;

public class WineCommandRequest implements Serializable {
    @JsonProperty
    private final String winePrefix;
    @JsonProperty
    private final String wineEnvironmentName;

    public WineCommandRequest() {
        this.winePrefix = "";
        this.wineEnvironmentName = "";
    }

    public WineCommandRequest(String wineEnvironmentName, String winePrefix) {
        this.winePrefix = winePrefix;
        this.wineEnvironmentName = wineEnvironmentName;
    }

    public String getWinePrefix() {
        return winePrefix;
    }

    public String getWineEnvironmentName() {
        return wineEnvironmentName;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        WineCommandRequest that = (WineCommandRequest) o;
        return Objects.equals(winePrefix, that.winePrefix);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(winePrefix);
    }
}
