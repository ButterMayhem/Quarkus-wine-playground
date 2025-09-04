package com.example.backend.command.model.wine.template;

import java.nio.file.Path;

public class WinePrefix {
    public static final String customPathSuffix = "managedWineEnv";
    private final String winePrefix;
    private final String wineEnvironmentName;

    public WinePrefix(String winePrefix, String wineEnvironmentName) {
        this.winePrefix = winePrefix;
        this.wineEnvironmentName = wineEnvironmentName;
    }

    public Path getWinePrefixPath() {
        return Path.of(winePrefix).resolve(WinePrefix.customPathSuffix);
    }

    public Path getWinePrefixWithoutCustomSuffix() {
        return Path.of(winePrefix);
    }

    public String getWineEnvironmentName() {
        return wineEnvironmentName;
    }
    @Override
    public String toString() {
        return getWinePrefixPath().toString();
    }
}
