package com.example.backend.filehandler.model;

import com.example.backend.command.CommandExecutor;
import com.example.backend.command.CommandResult;
import com.example.backend.command.model.filehandling.UntarCommand;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class RunnerDownloader {
    private final Logger logger = Logger.getLogger(RunnerDownloader.class.getName());

    @Inject
    CommandExecutor commandExecutor;

    public Optional<File> downloadLatestReleaseFromGithub(URI githubReleaseURI, final Path resultFolderPath,
                                                          final String stringToFind) {
        String latestReleaseUrl = null;
        String fileName = null;
        if (!tryCreateDirectories(resultFolderPath)) {
            return Optional.empty();
        }
        try (HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).build()) {
            HttpRequest githubReleasesRequest = HttpRequest.newBuilder()
                    .uri(githubReleaseURI)
                    .build();
            try {
                HttpResponse<String> response = client.send(githubReleasesRequest,
                        HttpResponse.BodyHandlers.ofString());
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(response.body());
                JsonNode assets = jsonNode.get("assets");
                for (JsonNode asset : assets) {
                    String assetName = asset.get("name").asText();
                    String downloadUrl = asset.get("browser_download_url").asText();
                    if ((downloadUrl.endsWith(".tar.gz") || downloadUrl.endsWith(".tar.xz")) && downloadUrl.contains(stringToFind)) {
                        latestReleaseUrl = downloadUrl;
                        fileName = assetName;
                        break;
                    }
                }
                if (latestReleaseUrl == null) {
                    logger.log(Level.WARNING, "Failed to find latest release for file with URL {0}, exception {1}",
                            new Object[]{githubReleaseURI});
                    return Optional.empty();
                }
            } catch (IOException | InterruptedException e) {
                logger.log(Level.WARNING, "Failed to download file with URL {0}, exception {1}",
                        new Object[]{githubReleaseURI, e});
                return Optional.empty();
            }


            HttpRequest latestReleaseDownloadRequest =
                    HttpRequest.newBuilder().uri(URI.create(latestReleaseUrl)).build();

            final HttpResponse<InputStream> response = client.send(latestReleaseDownloadRequest,
                    HttpResponse.BodyHandlers.ofInputStream());
            final Path temporaryDownloadFilePath = resultFolderPath.resolve("temp." + fileName);
            try (InputStream inputStream = response.body()) {
                Files.write(temporaryDownloadFilePath, inputStream.readAllBytes());
            }

            return extractTar(temporaryDownloadFilePath, resultFolderPath);
        } catch (InterruptedException | IOException e) {
            logger.log(Level.WARNING, "Failed to download file with URL {0}, exception {1}",
                    new Object[]{githubReleaseURI, e});
            return Optional.empty();
        }
    }

    public Optional<File> extractTar(Path temporaryDownloadFilePath, Path resultFolderPath) {
        if (!tryCreateDirectories(resultFolderPath)) {
            return Optional.empty();
        }
        UntarCommand untarCommand = new UntarCommand(temporaryDownloadFilePath, resultFolderPath);
        final CommandResult result = commandExecutor.execute(untarCommand);
        if (result.exitCode() == 0) {
            temporaryDownloadFilePath.toFile().delete();
        }
        return Optional.of(resultFolderPath.toFile());
    }


    private boolean tryCreateDirectories(Path path) {
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            logger.log(Level.WARNING, "Failed to create directory for path {0}", e);
            return false;
        }
        return true;
    }
}
