package com.example.command;

import com.example.command.model.WineCommandTemplate;
import com.example.command.model.wine.CreateWineEnvironmentCommand;
import com.example.command.model.wine.IsWinePresentCommand;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.nio.file.Files;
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
        return wineCommandExecutorService.execute(new IsWinePresentCommand());
    }

    @POST
    @Path("createEnvironment")
    public CommandResult execute(WineCommandTemplate command) {
        logger.info("Executing createEnvironment: " + command);
        if (Files.notExists(java.nio.file.Path.of(command.getWinePrefix()))) {
            throw new RuntimeException(String.format("Directory %s does not exist", command.getWinePrefix()));
        }
        final CommandResult result = wineCommandExecutorService.execute(new CreateWineEnvironmentCommand(command));
        logger.info("Result of command: " + result);
        return result;
    }

}
