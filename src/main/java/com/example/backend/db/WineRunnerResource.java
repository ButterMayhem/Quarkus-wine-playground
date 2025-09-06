package com.example.backend.db;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import org.jboss.logging.Logger;

import java.util.List;

@Path("entity/WineRunner")
@Produces("application/json")
@Consumes("application/json")
public class WineRunnerResource {

    private static final Logger LOGGER = Logger.getLogger(WineEnvironmentResource.class.getName());

    @GET
    @Transactional
    public List<WineRunnerEntity> get() {
        return WineRunnerEntity.listAll();
    }

    @GET
    @Path("{id}")
    @Transactional
    public WineRunnerEntity getSingle(String id) {
        WineRunnerEntity entity = WineRunnerEntity.findById(id);
        if (entity == null) {
            throw new WebApplicationException("WineRunnerEntity with id of " + id + " does not exist.", 404);
        }
        return entity;
    }

    @PUT
    @Transactional
    public WineRunnerEntity add(WineRunnerEntity wineRunnerEntity) {
        wineRunnerEntity.persistAndFlush();
        return wineRunnerEntity;
    }

    @PUT
    @Path("{id}")
    @Transactional
    public WineRunnerEntity update(String id, WineRunnerEntity WineRunnerEntity) {
        if (WineRunnerEntity.runnerName == null) {
            throw new WebApplicationException("WineRunnerEntity name was not set on request.", 422);
        }

        WineRunnerEntity entity = WineRunnerEntity.findById(id);

        if (entity == null) {
            throw new WebApplicationException("WineRunnerEntity with id of " + id + " does not exist.", 404);
        }

        entity = WineRunnerEntity;

        return entity;
    }

}
