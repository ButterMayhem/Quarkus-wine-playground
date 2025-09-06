package com.example;

import com.example.backend.db.WineRunnerEntity;
import com.example.backend.db.WineRunnerResource;
import com.example.backend.filehandler.FileHandlerPathConstants;
import com.example.backend.filehandler.model.RunnerDownloader;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.example.backend.command.CommandResult.RESPONSE_COMMAND_EXIT_CODE;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class FileHandlerFilesystemServiceTest {
    @Inject
    RunnerDownloader runnerDownloader;
    @Inject
    WineRunnerResource wineRunnerResource;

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
    public void testFileHandler_DownloadLatestProtonGE() {
        Response response = when().get("filehandler/latestProtonGE");
        assertEquals(200, response.statusCode());
        JsonPath jsonPath = response.jsonPath();
        final String runnerName = jsonPath.getString("name");
        List<WineRunnerEntity> wineRunnerEntity = wineRunnerResource.get();
        assertNotNull(WineRunnerEntity.findById(runnerName));
    }

    @Test
    @EnabledIfSystemProperty(named = "quarkus.profile", matches = "prod")
    public void testFileHandler_DownloadLatestKron4ekTkg() {
        Response response = when().get("filehandler/latestKron4ekTkg");
        assertEquals(200, response.statusCode());
        JsonPath jsonPath = response.jsonPath();
        final String runnerName = jsonPath.getString("name");
        assertNotNull(WineRunnerEntity.findById(runnerName));
    }

    private static void createFileIfFileDoesNotExist(Path path) throws IOException {
        if (!Files.exists(path)) {
            Files.write(path, "someText".getBytes());
        }
    }


}
