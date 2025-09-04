package com.example.backend.translation;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Locale;

@Path("translation")
public class TranslationResource {
    TranslationService translationService;


    LocaleConfig localeConfig;
    @Inject
    public TranslationResource(TranslationService translationService, LocaleConfig localeConfig) {
        this.translationService = translationService;
        this.localeConfig = localeConfig;
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("{key}")
    public String getTranslation(@QueryParam("locale") String locale, @PathParam("key") String key) {
        if (locale == null) {
            return translationService.translate(key);
        } else {
            return translationService.translate(key, locale);
        }
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/setLocale/{locale}")
    public Response setLocale(@PathParam("locale") String locale) {
        localeConfig.setLocale(Locale.of(locale));
        return Response.ok().build();
    }
}
