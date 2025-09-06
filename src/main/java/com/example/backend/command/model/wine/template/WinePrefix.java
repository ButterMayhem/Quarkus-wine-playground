package com.example.backend.command.model.wine.template;

import java.nio.file.Path;
import java.nio.file.Paths;

public class WinePrefix {
    public static final String customPathSuffix = "managedWineEnv";
    private final String winePrefix;
    private final String wineEnvironmentName;

    public WinePrefix(String winePrefix, String wineEnvironmentName) {
        this.winePrefix = winePrefix;
        this.wineEnvironmentName = wineEnvironmentName;
    }

    public Path getWinePrefixPath() {
        Path winePrefixPath = Paths.get(winePrefix);
        if (winePrefix.endsWith(customPathSuffix)) {
            return winePrefixPath;
        }
        return winePrefixPath.resolve(WinePrefix.customPathSuffix);
    }

    public Path getWinePrefixWithoutCustomSuffix() {
        if (winePrefix.endsWith(customPathSuffix)) {
            return Path.of(winePrefix.substring(0, winePrefix.length() - customPathSuffix.length()));
        }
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
