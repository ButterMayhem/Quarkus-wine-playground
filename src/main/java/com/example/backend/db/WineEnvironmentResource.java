package com.example.backend.db;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import org.jboss.logging.Logger;

import java.util.List;

@Path("entity/WineEnvironment")
@Produces("application/json")
@Consumes("application/json")
public class WineEnvironmentResource {

    private static final Logger LOGGER = Logger.getLogger(WineEnvironmentResource.class.getName());

    @GET
    @Transactional
    public List<WineEnvironmentEntity> get() {
        return WineEnvironmentEntity.listAll();
    }

    @GET
    @Path("{id}")
    @Transactional
    public WineEnvironmentEntity getSingle(String id) {
        WineEnvironmentEntity entity = WineEnvironmentEntity.findById(id);
        if (entity == null) {
            throw new WebApplicationException("WineEnvironmentEntity with id of " + id + " does not exist.", 404);
        }
        return entity;
    }

    @PUT
    @Path("{id}")
    @Transactional
    public WineEnvironmentEntity update(String id, WineEnvironmentEntity wineEnvironmentEntity) {
        if (wineEnvironmentEntity.wineEnvironmentName == null) {
            throw new WebApplicationException("WineEnvironmentEntity wineEnvironmentName was not set on request.", 422);
        }

        WineEnvironmentEntity entity = WineEnvironmentEntity.findById(id);

        if (entity == null) {
            throw new WebApplicationException("WineEnvironmentEntity with id of " + id + " does not exist.", 404);
        }
        entity.wineEnvironmentName = wineEnvironmentEntity.wineEnvironmentName;
        entity.wineRunnerEntity = wineEnvironmentEntity.wineRunnerEntity;
        entity.winePrefix = wineEnvironmentEntity.winePrefix;
        entity.dllOverrides = wineEnvironmentEntity.dllOverrides;
        entity.additionalAttributes = wineEnvironmentEntity.additionalAttributes;
        return entity;
    }

}
