package com.example;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

import static com.example.command.CommandResult.RESPONSE_COMMAND_EXIT_CODE;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class FileHandlerFilesystemServiceTest {
    @Test
    public void testFileHandlerFilesystem() {
        when().get("filehandler/registerMime").then().body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        assertTrue(Files.exists(Paths.get("filehandler/registerMime")));
    }
}
