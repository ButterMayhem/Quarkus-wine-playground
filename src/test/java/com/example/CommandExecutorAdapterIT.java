package com.example;

import com.example.command.model.WineCommandTemplate;
import io.quarkus.test.junit.QuarkusIntegrationTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;

// todo run these in a container
@QuarkusIntegrationTest
public class CommandExecutorAdapterIT {
    @Test
    public void testCreateWineEnvironment() throws IOException {
        WineCommandTemplate command =
                new WineCommandTemplate(Files.createTempDirectory(UUID.randomUUID().toString()).toString(),
                        new String[0]);

        given().contentType(ContentType.JSON).body(command).when().post("/command/wine/createEnvironment").then()
                .statusCode(200).body("exitCode", equalTo(0));
    }

    @Test
    public void testIsWinePresentCommand() {
        given().contentType(ContentType.JSON).when().get("/command/wine/isWinePresent").then().statusCode(200).body(
                "exitCode", equalTo(0));
    }
}