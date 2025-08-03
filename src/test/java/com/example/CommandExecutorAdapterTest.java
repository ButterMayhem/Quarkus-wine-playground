package com.example;

import com.example.command.model.WineCommandTemplate;
import com.example.command.model.wine.WinePrefix;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class CommandExecutorAdapterTest {
    @Test
    public void testCreateWineEnvironment() throws IOException {
        Path pathToTempDir = Files.createTempDirectory(UUID.randomUUID().toString());
        WineCommandTemplate command =
                new WineCommandTemplate(pathToTempDir.toString(),
                        new String[0]);

        given().contentType(ContentType.JSON).body(command).when().post("/command/wine/createEnvironment").then()
                .statusCode(200).body("exitCode", equalTo(0));
        assertTrue(Files.exists(pathToTempDir));
        assertTrue(Files.isDirectory(pathToTempDir));
        assertTrue(Files.exists(pathToTempDir.resolve(WinePrefix.customPathSuffix)));
        assertTrue(Files.exists(pathToTempDir.resolve(WinePrefix.customPathSuffix, "drive_c")));
    }

    @Test
    public void testIsWinePresentCommand() {
        given().contentType(ContentType.JSON).when().get("/command/wine/isWinePresent").then().statusCode(200).body(
                "exitCode", equalTo(0));
    }
}