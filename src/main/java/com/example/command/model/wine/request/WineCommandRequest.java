package com.example.command.model.wine.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class WineCommandRequest implements Serializable {
    @JsonProperty
    private final String winePrefix;
    @JsonProperty
    private final List<String> args;

    public WineCommandRequest(String winePrefix, List<String> args) {
        this.winePrefix = winePrefix;
        this.args = args;
    }

    public String winePrefix() {
        return winePrefix;
    }

    public List<String> args() {
        return args;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (WineCommandRequest) obj;
        return Objects.equals(this.winePrefix, that.winePrefix) &&
                Objects.equals(this.args, that.args);
    }

    @Override
    public int hashCode() {
        return Objects.hash(winePrefix, args);
    }

}
