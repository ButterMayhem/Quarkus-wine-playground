package com.example.backend.filehandler;

import com.example.backend.command.CommandResult;
import com.example.backend.command.model.filehandling.RunnerDownloadResult;
import com.example.backend.filehandler.model.runner.Kron4ekTkgRunner;
import com.example.backend.filehandler.model.runner.ProtonGeRunner;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("filehandler")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FileHandlerFilesystemResource {

    Kron4ekTkgRunner kron4ekTkgRunner;
    ProtonGeRunner protonGeRunner;
    FileHandlerFilesystemService fileHandlerFilesystemService;


    @Inject
    public FileHandlerFilesystemResource(FileHandlerFilesystemService fileHandlerFilesystemService,
                                         ProtonGeRunner protonGeRunner, Kron4ekTkgRunner kron4ekTkgRunner) {
        this.fileHandlerFilesystemService = fileHandlerFilesystemService;
        this.protonGeRunner = protonGeRunner;
        this.kron4ekTkgRunner = kron4ekTkgRunner;
    }

    @GET
    @Path("registerMime")
    public CommandResult execute() {
        // todo Open GUI so user can select wine prefix
        return fileHandlerFilesystemService.register();
    }

    @GET
    @Path("latestProtonGE")
    public RunnerDownloadResult downloadLatestProtonGE() {
        return fileHandlerFilesystemService.downloadLatestRunner(protonGeRunner);
    }

    @GET
    @Path("latestKron4ekTkg")
    public RunnerDownloadResult downloadLatestKron4ekTkg() {
        return fileHandlerFilesystemService.downloadLatestRunner(kron4ekTkgRunner);
    }
}
