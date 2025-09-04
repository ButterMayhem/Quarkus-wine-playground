package com.example.backend.filehandler.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.GZIPInputStream;

@ApplicationScoped
public class RunnerDownloader {
    private final Logger logger = Logger.getLogger(RunnerDownloader.class.getName());

    public Optional<File> downloadLatestReleaseFromGithub(URI githubReleaseURI, final Path resultFolderPath) {
        String latestReleaseUrl = null;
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
                List<JsonNode> assets = jsonNode.get("assets").findValues("browser_download_url");
                for (JsonNode asset : assets) {
                    if (asset.asText().endsWith(".tar.gz")) {
                        latestReleaseUrl = asset.asText();
                        break;
                    }
                }
                if (latestReleaseUrl == null || latestReleaseUrl.isEmpty()) {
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
            final Path temporaryDownloadFilePath = resultFolderPath.resolve("tempDownload");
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

        try (InputStream fileInputStream = new FileInputStream(temporaryDownloadFilePath.toFile());
             GZIPInputStream gzipInputStream = new GZIPInputStream(fileInputStream);
             TarArchiveInputStream tarInputStream = new TarArchiveInputStream(gzipInputStream)) {

            TarArchiveEntry entry;
            while ((entry = tarInputStream.getNextEntry()) != null) {
                File outputFile = new File(resultFolderPath.toFile(), entry.getName());
                if (entry.isDirectory()) {
                    if (!tryCreateDirectories(entry.getPath())) {
                        return Optional.empty();
                    }
                } else {
                    Files.write(outputFile.toPath(), tarInputStream.readAllBytes());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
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
