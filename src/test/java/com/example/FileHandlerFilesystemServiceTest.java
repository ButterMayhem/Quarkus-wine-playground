package com.example;

import com.example.filehandler.FileHandlerFilesystemService;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.example.command.CommandResult.RESPONSE_COMMAND_EXIT_CODE;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class FileHandlerFilesystemServiceTest {
    @Test
    public void testFileHandlerFilesystemService__FilesDontExist() throws IOException {
        Files.deleteIfExists(FileHandlerFilesystemService.DESKTOP_FILE_PATH);
        Files.deleteIfExists(FileHandlerFilesystemService.MIME_PATH);

        when().get("filehandler/registerMime").then().body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));

        assertTrue(Files.exists(FileHandlerFilesystemService.DESKTOP_FILE_PATH));
        assertTrue(Files.exists(FileHandlerFilesystemService.MIME_PATH));
    }


    @Test
    public void testFileHandlerFilesystem__FilesAlreadyExist() throws IOException {
        createFileIfFileDoesNotExist(FileHandlerFilesystemService.DESKTOP_FILE_PATH);

        createFileIfFileDoesNotExist(FileHandlerFilesystemService.MIME_PATH);

        when().get("filehandler/registerMime").then().body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        assertTrue(Files.exists(FileHandlerFilesystemService.DESKTOP_FILE_PATH));
        assertTrue(Files.exists(FileHandlerFilesystemService.MIME_PATH));
    }

    private static void createFileIfFileDoesNotExist(Path path) throws IOException {
        if (!Files.exists(path)) {
            Files.write(path, "someText".getBytes());
        }
    }
}
