package com.example;

import com.example.backend.command.model.wine.template.WinePrefix;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WinePrefixTest {

    @Test
    public void testWinePrefix() {
        final String testPath = "/someTest/abc";
        WinePrefix winePrefix = new WinePrefix(testPath, "abc");

        assertEquals(Path.of(testPath).resolve(WinePrefix.customPathSuffix),
                Path.of(winePrefix.getWinePrefixPath().toString()));
        assertEquals(Path.of(testPath).resolve(WinePrefix.customPathSuffix), Path.of(winePrefix.toString()));
        assertEquals(testPath, winePrefix.getWinePrefixWithoutCustomSuffix().toString());
    }
}
