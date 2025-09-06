package com.example.backend.command;

import com.example.backend.command.model.wine.CreateWineEnvironmentCommandInternal;
import com.example.backend.command.model.wine.WineRunExeCommandInternal;
import com.example.backend.command.model.wine.request.WineAddDllOverrideRequest;
import com.example.backend.command.model.wine.request.WineCommandRequest;
import com.example.backend.command.model.wine.request.WineDeleteDllOverrideRequest;
import com.example.backend.command.model.wine.request.WineRunExeRequest;
import com.example.backend.command.model.wine.template.WineCommandTemplateInternal;
import com.example.backend.command.model.wine.template.WinePrefix;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;
import java.util.logging.Logger;

@Path("command/wine")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WineCommandExecutorResource {
    private final Logger logger = Logger.getLogger(WineCommandExecutorResource.class.getName());

    WineCommandExecutorService wineCommandExecutorService;

    @Inject
    public WineCommandExecutorResource(WineCommandExecutorService wineCommandExecutorService) {
        this.wineCommandExecutorService = wineCommandExecutorService;
    }

    @GET
    @Path("isWinePresent")
    public CommandResult isWinePresent() {
        return wineCommandExecutorService.getWineVersion();
    }

    @POST
    @Path("createEnvironment")
    @Transactional
    public CommandResult createEnvironment(WineCommandRequest command) {
        return wineCommandExecutorService.executeCreateWineEnvironment(new CreateWineEnvironmentCommandInternal(new WinePrefix(command.getWinePrefix(), command.getWineEnvironmentName())));
    }

    @POST
    @Path("runExe")
    public CommandResult runExe(WineRunExeRequest command) {
        return wineCommandExecutorService.runExe(new WineRunExeCommandInternal(new WinePrefix(command.getWinePrefix()
                , command.getWineEnvironmentName()),
                command.getExeAbsolutePath()));
    }

    @POST
    @Path("addDllOverride")
    @Transactional
    public CommandResult addDllOverride(WineAddDllOverrideRequest command) {
        return wineCommandExecutorService.addDllOverride(command);
    }

    @GET
    @Path("getDllOverrides")
    public Map<String, String> getDllOverrides() {
        return wineCommandExecutorService.getDllOverrides();
    }

    @DELETE
    @Transactional
    @Path("deleteDllOverride")
    public CommandResult deleteDllOverride(WineDeleteDllOverrideRequest command) {
        return wineCommandExecutorService.deleteDllOverride(command.getWineEnvironmentName(),
                command.getSelectedItem());
    }

    @DELETE
    @Path("deleteEnvironment")
    @Transactional
    public CommandResult deleteEnvironment(WineCommandRequest command) {
        return wineCommandExecutorService.deleteWineEnvironment(new WineCommandTemplateInternal(new WinePrefix(command.getWinePrefix(), command.getWineEnvironmentName()
        )));
    }

}
