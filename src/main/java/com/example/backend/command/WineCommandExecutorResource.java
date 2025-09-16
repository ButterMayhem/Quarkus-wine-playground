package com.example.backend.command;

import com.example.backend.command.model.wine.CreateWineEnvironmentCommandInternal;
import com.example.backend.command.model.wine.WineRunExeCommandInternal;
import com.example.backend.command.model.wine.request.*;
import com.example.backend.command.model.wine.template.WineCommandTemplateInternal;
import com.example.backend.command.model.wine.template.WinePrefix;
import com.example.backend.db.WineEnvironmentEntity;
import com.example.backend.db.WineEnvironmentResource;
import com.example.backend.db.WineRunnerResource;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Path("command/wine")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WineCommandExecutorResource {
    private final Logger logger = Logger.getLogger(WineCommandExecutorResource.class.getName());
    WineRunnerResource wineRunnerResource;
    WineCommandExecutorService wineCommandExecutorService;
    WineEnvironmentResource wineEnvironmentResource;

    @Inject
    public WineCommandExecutorResource(WineCommandExecutorService wineCommandExecutorService,
                                       WineEnvironmentResource wineEnvironmentResource,
                                       WineRunnerResource wineRunnerResource) {
        this.wineEnvironmentResource = wineEnvironmentResource;
        this.wineCommandExecutorService = wineCommandExecutorService;
        this.wineRunnerResource = wineRunnerResource;
    }

    @GET
    @Path("isWinePresent")
    public CommandResult isWinePresent() {
        return wineCommandExecutorService.getWineVersion();
    }

    @POST
    @Path("createEnvironment")
    @Transactional
    public CommandResult createEnvironment(WineCreateEnvironmentRequest command) {
        return wineCommandExecutorService.executeCreateWineEnvironment(new CreateWineEnvironmentCommandInternal(new WinePrefix(command.getWinePrefix(), command.getWineEnvironmentName())));
    }

    @POST
    @Path("runExe")
    @Transactional
    public CommandResult runExe(WineRunExeRequest command) {
        WineEnvironmentEntity wineEnvironmentEntity = WineEnvironmentEntity.findById(command.getWineEnvironmentName());
        List<WineEnvironmentEntity> listofAll = WineEnvironmentEntity.listAll();
        return wineCommandExecutorService.runExe(new WineRunExeCommandInternal(wineEnvironmentEntity,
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
    @Transactional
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
        return wineCommandExecutorService.deleteWineEnvironment(new WineCommandTemplateInternal(new WinePrefix(wineEnvironmentResource.getSingle(command.getWineEnvironmentName()).winePrefix,
                command.getWineEnvironmentName()
        )));
    }

}
