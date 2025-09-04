package com.example;

import com.example.backend.filehandler.model.RunnerDownloader;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class RunnerDownloaderTest {
    @Inject
    RunnerDownloader runnerDownloader;

    @Test
    public void testExtractTar() throws IOException {
        Path pathToTemporaryDirectory = Files.createTempDirectory(UUID.randomUUID().toString());
        File testFile = new File(pathToTemporaryDirectory.resolve("testFile.txt").toUri());
        String testFileContent = "Hello, World!";
        Files.write(testFile.toPath(), testFileContent.getBytes());

        String testArchiveName = "testFile.tar.gz";
        try (FileOutputStream fileOutputStream =
                     new FileOutputStream(pathToTemporaryDirectory.resolve(testArchiveName).toFile());
             TarArchiveOutputStream tarArchiveOutputStream =
                     new TarArchiveOutputStream(new GZIPOutputStream(fileOutputStream))) {
            TarArchiveEntry tarArchiveEntry = new TarArchiveEntry(testFile, testFile.getName());
            tarArchiveOutputStream.putArchiveEntry(tarArchiveEntry);
            tarArchiveOutputStream.write(testFileContent.getBytes());
            tarArchiveOutputStream.closeArchiveEntry();

        }

        final File pathToInflatedFile = new File(pathToTemporaryDirectory.resolve(testArchiveName).toUri());
        assertTrue(pathToInflatedFile.exists());
        assertTrue(pathToInflatedFile.isFile());
        Path resultPath = pathToTemporaryDirectory.resolve("result");
        runnerDownloader.extractTar(pathToInflatedFile.toPath(), resultPath);
        assertTrue(Files.exists(resultPath));
        assertTrue(Files.exists(resultPath.resolve(testFile.getName())));
        assertEquals(testFileContent,
                Files.readString(resultPath.resolve(testFile.getName())));
    }

}
