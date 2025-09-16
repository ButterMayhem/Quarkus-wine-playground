package com.example;

import com.example.backend.command.model.filehandling.RunnerDownloadResult;
import com.example.backend.command.model.wine.request.*;
import com.example.backend.command.model.wine.template.WinePrefix;
import com.example.backend.db.WineEnvironmentEntity;
import com.example.backend.db.WineEnvironmentResource;
import com.example.backend.db.WineRunnerEntity;
import com.example.backend.db.WineRunnerResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import static com.example.backend.command.CommandResult.RESPONSE_COMMAND_EXIT_CODE;
import static com.example.backend.command.CommandResult.RESPONSE_COMMAND_OUTPUT;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class CommandExecutorAdapterTest {

    private Path tempDirectory;

    private String testWineName;

    @Inject
    WineEnvironmentResource wineEnvironmentResource;
    @Inject
    WineRunnerResource wineRunnerResource;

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
            WineCreateEnvironmentRequest wineCreateEnvironmentRequest =
                    new WineCreateEnvironmentRequest(tempDirectory.toString(), testWineName);

            given().contentType(ContentType.JSON).body(wineCreateEnvironmentRequest).when().post("/command/wine" +
                            "/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            final Path pathToExe = Paths.get("testHelpers", "test.exe").toAbsolutePath();

            final WineRunExeRequest command = new WineRunExeRequest(List.of(),
                    pathToExe.toString(), testWineName);
            given().contentType(ContentType.JSON).body(command).when().post("/command/wine/runExe").then().statusCode(200).body(RESPONSE_COMMAND_OUTPUT, containsString("Hello, World!"));
        } finally {
            FileUtils.deleteDirectory(tempDirectory.toFile());
        }
    }

    @Test
    public void testAddDllOverride() {
        createWineEnvironment();
        String sampleDllOverride = "native";
        final WineAddDllOverrideRequest request = new WineAddDllOverrideRequest("icu.dll", sampleDllOverride,
                testWineName);

        given().contentType(ContentType.JSON).body(request).when().post("/command/wine/addDllOverride").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        final WineEnvironmentEntity dbResult =
                WineEnvironmentEntity.findById(testWineName);
        assertEquals(1, dbResult.dllOverrides.size());
        assertEquals("icu.dll=n;", dbResult.dllOverrides.getFirst());
    }

    @Test
    public void testRemoveDllOverride() {
        createWineEnvironment();
        String sampleDllOverride = "native";
        final WineAddDllOverrideRequest request = new WineAddDllOverrideRequest("icu.dll", sampleDllOverride,
                testWineName);

        given().contentType(ContentType.JSON).body(request).when().post("/command/wine/addDllOverride").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        final WineEnvironmentEntity dbResultAfterAdd = wineEnvironmentResource.getSingle(testWineName);
        String dllOverride = dbResultAfterAdd.dllOverrides.getFirst();
        assertEquals(1, dbResultAfterAdd.dllOverrides.size());
        assertEquals("icu.dll=n;", dllOverride);


        WineDeleteDllOverrideRequest deleteDllOverrideRequest = new WineDeleteDllOverrideRequest(dllOverride,
                testWineName);
        given().contentType(ContentType.JSON).body(deleteDllOverrideRequest).when().delete("/command/wine" +
                "/deleteDllOverride").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        final WineEnvironmentEntity dllOverrides = wineEnvironmentResource.getSingle(testWineName);
        assertEquals(0, dllOverrides.dllOverrides.size());
    }


    @Test
    public void testCreateAndDeleteWineEnvironment() throws IOException {
        try {

            WineCreateEnvironmentRequest wineCreateEnvironmentRequest =
                    new WineCreateEnvironmentRequest(tempDirectory.toString(), testWineName);
            given().contentType(ContentType.JSON).body(wineCreateEnvironmentRequest).when().post("/command/wine" +
                            "/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));

            WineCommandRequest wineCommandRequest = new WineCommandRequest(testWineName);
            given().contentType(ContentType.JSON).body(wineCommandRequest).when().delete("/command/wine" +
                    "/deleteEnvironment").then().statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            assertFalse(Files.exists(tempDirectory));
            assertNull(WineEnvironmentEntity.findById(testWineName));
        } finally {
            FileUtils.deleteDirectory(tempDirectory.toFile());
        }
    }

    @Test
    @EnabledIfSystemProperty(named = "quarkus.profile", matches = "prod")
    public void runWineExeWithKron4ek() throws IOException {
        try {
            WineCreateEnvironmentRequest wineCreateEnvironmentRequest =
                    new WineCreateEnvironmentRequest(tempDirectory.toString(), testWineName);

            given().contentType(ContentType.JSON).body(wineCreateEnvironmentRequest).when().post("/command/wine" +
                            "/createEnvironment").then()
                    .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
            final Path pathToExe = Paths.get("testHelpers", "test.exe").toAbsolutePath();
            Response runnerDownloadResponse = when().get("filehandler/latestKron4ekTkg");
            assertEquals(200, runnerDownloadResponse.statusCode());
            RunnerDownloadResult runnerDownloadResult = runnerDownloadResponse.as(RunnerDownloadResult.class);
            assertEquals(1, wineRunnerResource.get().size());
            WineEnvironmentEntity wineEnvironmentEntity = WineEnvironmentEntity.findById(testWineName);
            wineEnvironmentEntity.wineRunnerEntity = WineRunnerEntity.findById(runnerDownloadResult.name());

            given().contentType(ContentType.JSON).body(wineEnvironmentEntity).when().put("/entity/WineEnvironment/" + testWineName).then().statusCode(200);
            final WineRunExeRequest command = new WineRunExeRequest(List.of(),
                    pathToExe.toString(), testWineName);
            given().contentType(ContentType.JSON).body(command).when().post("/command/wine/runExe").then().statusCode(200).body(RESPONSE_COMMAND_OUTPUT, containsString("Hello, World!"));
        } finally {
            FileUtils.deleteDirectory(tempDirectory.toFile());
        }
    }

    private WineCommandRequest createWineEnvironment() {
        WineCreateEnvironmentRequest wineCreateEnvironmentRequest =
                new WineCreateEnvironmentRequest(tempDirectory.toString(), testWineName);

        given().contentType(ContentType.JSON).body(wineCreateEnvironmentRequest).when().post("/command/wine" +
                        "/createEnvironment").then()
                .statusCode(200).body(RESPONSE_COMMAND_EXIT_CODE, equalTo(0));
        assertTrue(Files.exists(tempDirectory));
        assertTrue(Files.isDirectory(tempDirectory));
        assertTrue(Files.exists(tempDirectory.resolve(WinePrefix.customPathSuffix)));
        assertTrue(Files.exists(tempDirectory.resolve(WinePrefix.customPathSuffix, "drive_c")));
        return wineCreateEnvironmentRequest;
    }
}