package com.example;

import com.example.backend.command.model.wine.request.WineAddDllOverrideRequest;
import com.example.backend.command.model.wine.request.WineCommandRequest;
import com.example.backend.command.model.wine.request.WineDeleteDllOverrideRequest;
import com.example.backend.command.model.wine.request.WineRunExeRequest;
import com.example.backend.command.model.wine.template.WinePrefix;
import com.example.backend.db.WineEnvironmentEntity;
import com.example.backend.db.WineEnvironmentResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import static com.example.backend.command.CommandResult.RESPONSE_COMMAND_EXIT_CODE;
import static com.example.backend.command.CommandResult.RESPONSE_COMMAND_OUTPUT;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class CommandExecutorAdapterTest {

    private Path tempDirectory;

    private String testWineName;
    @Inject
    WineEnvironmentResource wineEnvironmentResource;

    @BeforeEach
    public void setup() throws IOException {
        tempDirectory = Files.createTempDirectory(UUID.randomUUID().toString());
        testWineName = UUID.randomUUID().toString();
    }

    @AfterEach
    public void tearDown() throws IOException {
        FileUtils.deleteDirectory(tempDirectory.toFile());
    }

    @Test
    public void testCreateWineEnvironment() throws Exception {
        createWineEnvironment();
        final WineEnvironmentEntity dbResult =
                WineEnvironmentEntity.findById(testWineName);
        assertNotNull(dbResult);

        assertEquals(dbResult.winePrefix, new WinePrefix(tempDirectory.toString(), testWineName).toString());
    }

    @Test
    public void testIsWinePresentCommand() {
        given().contentType(ContentType.JSON).when().get("/command/wine/isWinePresent").then().statusCode(200).body(
                RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
    }

    @Test
    public void testRunExeWithWine() throws IOException {
        try {
            WineCommandRequest createWineCommand =
                    new WineCommandRequest(testWineName, tempDirectory.toString()
                    );

            given().contentType(ContentType.JSON).body(createWineCommand).when().post("/command/wine" +
                            "/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            final Path pathToExe = Paths.get("testHelpers", "test.exe").toAbsolutePath();

            final WineRunExeRequest command = new WineRunExeRequest(tempDirectory.toString(), List.of(),
                    pathToExe.toString(), testWineName);
            given().contentType(ContentType.JSON).body(command).when().post("/command/wine/runExe").then().statusCode(200).body(RESPONSE_COMMAND_OUTPUT, containsString("Hello, World!"));
        } finally {
            FileUtils.deleteDirectory(tempDirectory.toFile());
        }
    }

    @Test
    public void testAddDllOverride() {
        final WineCommandRequest wineCommandRequest = createWineEnvironment();
        String sampleDllOverride = "native";
        final WineAddDllOverrideRequest request = new WineAddDllOverrideRequest("icu.dll", sampleDllOverride,
                wineCommandRequest.getWinePrefix(),
                testWineName);

        given().contentType(ContentType.JSON).body(request).when().post("/command/wine/addDllOverride").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        final WineEnvironmentEntity dbResult =
                WineEnvironmentEntity.findById(testWineName);
        assertEquals(1, dbResult.dllOverrides.size());
        assertEquals("icu.dll=n;", dbResult.dllOverrides.getFirst());
    }

    @Test
    public void testRemoveDllOverride() {
        final WineCommandRequest wineCommandRequest = createWineEnvironment();
        String sampleDllOverride = "native";
        final WineAddDllOverrideRequest request = new WineAddDllOverrideRequest("icu.dll", sampleDllOverride,
                wineCommandRequest.getWinePrefix(),
                testWineName);

        given().contentType(ContentType.JSON).body(request).when().post("/command/wine/addDllOverride").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        final WineEnvironmentEntity dbResultAfterAdd = wineEnvironmentResource.getSingle(testWineName);
        String dllOverride = dbResultAfterAdd.dllOverrides.getFirst();
        assertEquals(1, dbResultAfterAdd.dllOverrides.size());
        assertEquals("icu.dll=n;", dllOverride);


        WineDeleteDllOverrideRequest deleteDllOverrideRequest = new WineDeleteDllOverrideRequest(dllOverride,
                wineCommandRequest.getWinePrefix(), testWineName);
        given().contentType(ContentType.JSON).body(deleteDllOverrideRequest).when().delete("/command/wine" +
                "/deleteDllOverride").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        final WineEnvironmentEntity dllOverrides = wineEnvironmentResource.getSingle(testWineName);
        assertEquals(0, dllOverrides.dllOverrides.size());
    }


    @Test
    public void testCreateAndDeleteWineEnvironment() throws IOException {
        try {

            WineCommandRequest createWineEnvironmentCommand =
                    new WineCommandRequest(testWineName, tempDirectory.toString()
                    );
            given().contentType(ContentType.JSON).body(createWineEnvironmentCommand).when().post("/command/wine" +
                            "/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));

            WineCommandRequest wineCommandRequest = new WineCommandRequest(testWineName, tempDirectory.toString());
            given().contentType(ContentType.JSON).body(wineCommandRequest).when().delete("/command/wine" +
                    "/deleteEnvironment").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            assertFalse(Files.exists(tempDirectory));
            assertNull(WineEnvironmentEntity.findById(testWineName));
        } finally {
            FileUtils.deleteDirectory(tempDirectory.toFile());
        }
    }

    private WineCommandRequest createWineEnvironment() {
        WineCommandRequest command =
                new WineCommandRequest(testWineName, tempDirectory.toString()
                );

        given().contentType(ContentType.JSON).body(command).when().post("/command/wine/createEnvironment").then()
                .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        assertTrue(Files.exists(tempDirectory));
        assertTrue(Files.isDirectory(tempDirectory));
        assertTrue(Files.exists(tempDirectory.resolve(WinePrefix.customPathSuffix)));
        assertTrue(Files.exists(tempDirectory.resolve(WinePrefix.customPathSuffix, "drive_c")));
        return command;
    }
}