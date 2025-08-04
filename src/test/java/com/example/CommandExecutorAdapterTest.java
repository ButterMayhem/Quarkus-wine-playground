package com.example;

import com.example.command.model.wine.request.WineCommandRequest;
import com.example.command.model.wine.request.WineRunExeRequest;
import com.example.command.model.wine.template.WinePrefix;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import static com.example.command.CommandResult.RESPONSE_COMMAND_EXIT_CODE;
import static com.example.command.CommandResult.RESPONSE_COMMAND_OUTPUT;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class CommandExecutorAdapterTest {

    @Test
    public void testCreateWineEnvironment() throws Exception {
        Path pathToTempDir = Files.createTempDirectory(UUID.randomUUID().toString());
        try {

            WineCommandRequest command =
                    new WineCommandRequest(pathToTempDir.toString(),
                            List.of());

            given().contentType(ContentType.JSON).body(command).when().post("/command/wine/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            assertTrue(Files.exists(pathToTempDir));
            assertTrue(Files.isDirectory(pathToTempDir));
            assertTrue(Files.exists(pathToTempDir.resolve(WinePrefix.customPathSuffix)));
            assertTrue(Files.exists(pathToTempDir.resolve(WinePrefix.customPathSuffix, "drive_c")));
            // todo ensure wineprefix exists in DB
        } finally {
            FileUtils.deleteDirectory(pathToTempDir.toFile());
        }
    }

    @Test
    public void testIsWinePresentCommand() {
        given().contentType(ContentType.JSON).when().get("/command/wine/isWinePresent").then().statusCode(200).body(
                RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
    }

    @Test
    public void testRunExeWithWine() throws IOException {
        Path pathToTempDir = Files.createTempDirectory(UUID.randomUUID().toString());
        try {
            WineCommandRequest createWineCommand =
                    new WineCommandRequest(pathToTempDir.toString(),
                            List.of());

            given().contentType(ContentType.JSON).body(createWineCommand).when().post("/command/wine" +
                            "/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            final Path pathToExe = Paths.get("testHelpers", "test.exe").toAbsolutePath();

            final WineRunExeRequest command = new WineRunExeRequest(pathToTempDir.toString(), List.of(),
                    pathToExe.toString());
            given().contentType(ContentType.JSON).body(command).when().post("/command/wine/runExe").then().statusCode(200).body(RESPONSE_COMMAND_OUTPUT, containsString("Hello, World!"));
        } finally {
            FileUtils.deleteDirectory(pathToTempDir.toFile());
        }
    }

    @Test
    public void testCreateAndDeleteWineEnvironment() throws IOException {
        Path pathToTempDir = Files.createTempDirectory(UUID.randomUUID().toString());
        try {

            WineCommandRequest createWineEnvironmentCommand =
                    new WineCommandRequest(pathToTempDir.toString(),
                            List.of());
            given().contentType(ContentType.JSON).body(createWineEnvironmentCommand).when().post("/command/wine" +
                            "/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));

            WineCommandRequest wineCommandRequest = new WineCommandRequest(pathToTempDir.toString(), List.of());
            given().contentType(ContentType.JSON).body(wineCommandRequest).when().post("/command/wine" +
                    "/deleteEnvironment").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            assertFalse(Files.exists(pathToTempDir));
            // todo list all wine envs and ensure its not there
        } finally {
            FileUtils.deleteDirectory(pathToTempDir.toFile());
        }
    }
}