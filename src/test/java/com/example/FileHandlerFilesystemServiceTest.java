package com.example;

import com.example.backend.filehandler.FileHandlerPathConstants;
import com.example.backend.filehandler.model.RunnerDownloader;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.example.backend.command.CommandResult.RESPONSE_COMMAND_EXIT_CODE;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class FileHandlerFilesystemServiceTest {
    @Inject
    RunnerDownloader runnerDownloader;

    @Test
    public void testFileHandlerFilesystemService__FilesDontExist() throws IOException {
        Files.deleteIfExists(FileHandlerPathConstants.APP_OS_REGISTRATION_DESKTOP_FILE_PATH);
        Files.deleteIfExists(FileHandlerPathConstants.APP_OS_REGISTRATION_MIME_PATH);

        when().get("filehandler/registerMime").then().body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));

        assertTrue(Files.exists(FileHandlerPathConstants.APP_OS_REGISTRATION_DESKTOP_FILE_PATH));
        assertTrue(Files.exists(FileHandlerPathConstants.APP_OS_REGISTRATION_MIME_PATH));
    }


    @Test
    public void testFileHandlerFilesystem__FilesAlreadyExist() throws IOException {
        createFileIfFileDoesNotExist(FileHandlerPathConstants.APP_OS_REGISTRATION_DESKTOP_FILE_PATH);

        createFileIfFileDoesNotExist(FileHandlerPathConstants.APP_OS_REGISTRATION_MIME_PATH);

        when().get("filehandler/registerMime").then().body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        assertTrue(Files.exists(FileHandlerPathConstants.APP_OS_REGISTRATION_DESKTOP_FILE_PATH));
        assertTrue(Files.exists(FileHandlerPathConstants.APP_OS_REGISTRATION_MIME_PATH));
    }

    @Test
    @EnabledIfSystemProperty(named = "quarkus.profile", matches = "prod")
    public void testFileHandler_DownloadLatestProtonGE() throws IOException {
        when().get("filehandler/latestProtonGE").then().body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
    }

    private static void createFileIfFileDoesNotExist(Path path) throws IOException {
        if (!Files.exists(path)) {
            Files.write(path, "someText".getBytes());
        }
    }


}
