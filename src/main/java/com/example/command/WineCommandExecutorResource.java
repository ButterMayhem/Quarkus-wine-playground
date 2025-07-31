package com.example.command;

import com.example.command.model.WineCommandTemplate;
import com.example.command.model.wine.CreateWineEnvironmentCommand;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.logging.Logger;

@Path("command/wine")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WineCommandExecutorResource {
    private final Logger logger = Logger.getLogger(WineCommandExecutorResource.class.getName());

    @Inject
    WineCommandExecutorService wineCommandExecutorService;

    @GET
    @Path("isWinePresent")
    public CommandResult isWinePresent() {
        return wineCommandExecutorService.getWineVersion();
    }

    @POST
    @Path("createEnvironment")
    @Transactional
    public CommandResult execute(WineCommandTemplate command) {
        return wineCommandExecutorService.executeCreateWineEnvironment(new CreateWineEnvironmentCommand(command));
    }

}
