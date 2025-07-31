package com.example;

import com.example.command.model.wine.WinePrefix;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WinePrefixTest {
    @Test
    public void testWinePrefix() {
        final String testPath = "/someTest/abc";
        WinePrefix winePrefix = new WinePrefix(testPath);

        assertEquals(testPath + WinePrefix.customPathSuffix, winePrefix.getWinePrefixPath().toString());
        assertEquals(testPath + WinePrefix.customPathSuffix, winePrefix.toString());
        assertEquals(testPath, winePrefix.getWinePrefixWithoutCustomSuffix().toString());
    }
}
