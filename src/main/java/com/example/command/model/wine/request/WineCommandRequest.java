package com.example.command.model.wine.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Objects;

public class WineCommandRequest implements Serializable {
    @JsonProperty
    private final String winePrefix;

    public WineCommandRequest() {
        this.winePrefix = "";
    }

    public WineCommandRequest(String winePrefix) {
        this.winePrefix = winePrefix;
    }

    public String winePrefix() {
        return winePrefix;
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
