package com.example.filehandler;

import com.example.command.CommandResult;
import com.example.filehandler.model.FileHandler;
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
    @Inject
    FileHandlerFilesystemService fileHandlerFilesystemService;

    @GET
    @Path("registerMime")
    public CommandResult execute() {
        // todo Open GUI so user can select wine prefix
        return fileHandlerFilesystemService.register(new FileHandler("com.example.myapp",
                "curl http://localhost:8080/command/wine/runExe %U", "exe"));
    }
}
