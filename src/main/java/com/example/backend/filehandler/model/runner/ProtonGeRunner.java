package com.example.backend.filehandler.model.runner;

import com.example.backend.command.model.filehandling.RunnerDownloadResult;
import com.example.backend.filehandler.FileHandlerPathConstants;
import com.example.backend.filehandler.model.RunnerDownloader;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.io.File;
import java.net.URI;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class ProtonGeRunner implements RunnerPort {
    private final Logger logger = Logger.getLogger(ProtonGeRunner.class.getName());
    private static final URI LATEST_PROTON_GE_URL =
            URI.create("https://api.github.com/repos/GloriousEggroll/proton-ge-custom/releases/latest");


    RunnerDownloader runnerDownloader;

    @Inject
    public ProtonGeRunner(RunnerDownloader runnerDownloader) {
        this.runnerDownloader = runnerDownloader;
    }

    @Override
    public RunnerDownloadResult downloadLatestRunner() {
        final Optional<File> result = runnerDownloader.downloadLatestReleaseFromGithub(LATEST_PROTON_GE_URL,
                FileHandlerPathConstants.RUNNER_APPDATA_PATH.resolve("Proton-GE-Temp"), "GE-Proton");

        if (result.isEmpty()) {
            logger.log(Level.WARNING, "Failed to download latest proton-ge");
            throw new RuntimeException("Failed to download latest proton-ge");
        }
        return new RunnerDownloadResult(result.get().getName(), result.get().getAbsolutePath(),
                getWineExePath(result.get()).toString());
    }

    @Override
    public File getWineExePath(File rootDirectory) {
        return rootDirectory.toPath().resolve("files", "bin", "wine").toFile();
    }


}
