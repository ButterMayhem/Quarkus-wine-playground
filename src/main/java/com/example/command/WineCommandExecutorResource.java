package com.example.command;

import com.example.command.model.wine.CreateWineEnvironmentCommandInternal;
import com.example.command.model.wine.WineRunExeCommandInternal;
import com.example.command.model.wine.request.WineCommandRequest;
import com.example.command.model.wine.request.WineRunExeRequest;
import com.example.command.model.wine.template.WineCommandTemplateInternal;
import com.example.command.model.wine.template.WinePrefix;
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
    public CommandResult createEnvironment(WineCommandRequest command) {
        return wineCommandExecutorService.executeCreateWineEnvironment(new CreateWineEnvironmentCommandInternal(new WinePrefix(command.winePrefix()),
                command.args()));
    }

    @POST
    @Path("runExe")
    public CommandResult runExe(WineRunExeRequest command) {
        return wineCommandExecutorService.runExe(new WineRunExeCommandInternal(new WinePrefix(command.winePrefix()),
                command.args(), command.getExeAbsolutePath()));
    }

    @POST
    @Path("deleteEnvironment")
    @Transactional
    public CommandResult deleteEnvironment(WineCommandRequest command) {
        return wineCommandExecutorService.deleteWineEnvironment(new WineCommandTemplateInternal(new WinePrefix(command.winePrefix()),
                command.args()));
    }

}
