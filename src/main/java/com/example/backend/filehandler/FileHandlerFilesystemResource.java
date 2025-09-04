package com.example.backend.filehandler;

import com.example.backend.command.CommandResult;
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

    FileHandlerFilesystemService fileHandlerFilesystemService;

    @Inject
    public FileHandlerFilesystemResource(FileHandlerFilesystemService fileHandlerFilesystemService) {
        this.fileHandlerFilesystemService = fileHandlerFilesystemService;
    }

    @GET
    @Path("registerMime")
    public CommandResult execute() {
        // todo Open GUI so user can select wine prefix
        return fileHandlerFilesystemService.register();
    }

    @GET
    @Path("latestProtonGE")
    public CommandResult downloadLatestProtonGE() {
        return fileHandlerFilesystemService.downloadLatestProtonGE();
    }
}
