package com.example.backend.filehandler.model.runner;

import com.example.backend.command.CommandResult;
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
    public CommandResult downloadLatestRunner() {
        final Optional<File> result = runnerDownloader.downloadLatestReleaseFromGithub(LATEST_PROTON_GE_URL,
                FileHandlerPathConstants.RUNNER_APPDATA_PATH.resolve("Proton-GE-Temp"));

        if (result.isEmpty()) {
            logger.log(Level.WARNING, "Failed to download latest proton-ge");
            return new CommandResult(-1, "", "FileDownloadFailed" + LATEST_PROTON_GE_URL);
        }
        return new CommandResult(0, "FileDownloadSucceeded" + LATEST_PROTON_GE_URL, "");
    }


}
