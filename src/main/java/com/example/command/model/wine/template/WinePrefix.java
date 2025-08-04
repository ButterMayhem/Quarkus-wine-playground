package com.example.command.model.wine.template;

import java.nio.file.Path;

public class WinePrefix {
    public static final String customPathSuffix = "managedWineEnv";
    private final String winePrefix;

    public WinePrefix(String winePrefix) {
        this.winePrefix = winePrefix;
    }

    public Path getWinePrefixPath() {
        return Path.of(winePrefix).resolve(WinePrefix.customPathSuffix);
    }

    public Path getWinePrefixWithoutCustomSuffix() {
        return Path.of(winePrefix);
    }

    @Override
    public String toString() {
        return getWinePrefixPath().toString();
    }
}
