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
public class Kron4ekTkgRunner implements RunnerPort {
    private final Logger logger = Logger.getLogger(Kron4ekTkgRunner.class.getName());
    private static final URI LATEST_KRON4EK_TKG_URL =
            URI.create("https://api.github.com/repos/Kron4ek/Wine-Builds/releases/latest");


    RunnerDownloader runnerDownloader;

    @Inject
    public Kron4ekTkgRunner(RunnerDownloader runnerDownloader) {
        this.runnerDownloader = runnerDownloader;
    }

    @Override
    public RunnerDownloadResult downloadLatestRunner() {
        final Optional<File> result = runnerDownloader.downloadLatestReleaseFromGithub(LATEST_KRON4EK_TKG_URL,
                FileHandlerPathConstants.RUNNER_APPDATA_PATH.resolve("Kron4ek-TKG-Temp"), "-tkg-amd64.");

        if (result.isEmpty()) {
            logger.log(Level.WARNING, "Failed to download latest Kron4ek-TKG-Temp");
            return new RunnerDownloadResult(null, null, null);
        }
        return new RunnerDownloadResult(result.get().getName(), result.get().getAbsolutePath(),
                getWineExePath(result.get()).toString());
    }

    @Override
    public File getWineExePath(File rootDirectory) {
        final File[] files = rootDirectory.listFiles();
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("Directory " + rootDirectory.getAbsolutePath() + " does not exist");
        }
        return files[0].toPath().resolve("bin", "wine").toFile();
    }


}
