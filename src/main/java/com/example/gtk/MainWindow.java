package com.example.gtk;

import com.example.command.WineCommandExecutorResource;
import com.example.command.model.wine.request.WineCommandRequest;
import com.example.translation.TranslationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.runtime.Startup;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.gnome.gio.Cancellable;
import org.gnome.gio.File;
import org.gnome.gtk.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
@Startup
public class MainWindow {
    private final Logger logger = Logger.getLogger(MainWindow.class.getName());
    public static URI QUARKUS_BACKEND_URI = URI.create("http://localhost:8080");

    @ConfigProperty(name = "gui.skip", defaultValue = "true")
    boolean skipGui;

    Application application;

    WineCommandExecutorResource wineCommandExecutorResource;

    TranslationService translationService;

    @Inject
    public MainWindow(Application application, WineCommandExecutorResource wineCommandExecutorResource,
                      TranslationService translationService) {
        this.translationService = translationService;
        this.application = application;
        this.wineCommandExecutorResource = wineCommandExecutorResource;
    }

    @PostConstruct
    public void showHelloWorld() {
        if (skipGui) {
            return;
        }

        var box = Box.builder()
                .setOrientation(Orientation.VERTICAL)
                .setHalign(Align.CENTER)
                .setValign(Align.CENTER)
                .build();
        var createWineEnvironment = Button.withLabel(translationService.translate("CreateNewWineEnvironment"));
        createWineEnvironment.onClicked(this::handleButton);
        box.append(createWineEnvironment);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        application.getActiveWindow().setChild(box);
    }

    private void persistWineEnv(File result) {
        try (HttpClient httpClient = HttpClient.newBuilder().build()) {
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(new WineCommandRequest(result.getPath()));
            HttpRequest request =
                    HttpRequest.newBuilder().uri(URI.create(QUARKUS_BACKEND_URI + "/command/wine/createEnvironment")).POST(HttpRequest.BodyPublishers.ofString(json)).build();
            final HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            final JsonNode responseParsedJson = objectMapper.readTree(response.body());
            if (responseParsedJson.has("error")) {
                GtkNotification.createGtkNotification(responseParsedJson.get("error").toString(), translationService);
            } else {
                GtkNotification.createGtkNotification(responseParsedJson.get("output").toString(), translationService);
            }

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleButton() {

        FileDialog fileDialog = new FileDialog();
        fileDialog.setTitle(translationService.translate("SelectFolderForWineEnvironment"));
        fileDialog.selectFolder(application.getActiveWindow(), Cancellable.builder().build(),
                (_, res, _) -> {
                    try {
                        final File result = fileDialog.selectFolderFinish(res);
                        persistWineEnv(result);
                    } catch (Exception e) {
                        logger.log(Level.SEVERE, "Selecting directory for wine environment creation failed: {0}", e);
                        GtkNotification.createGtkNotification(e.toString(),
                                translationService);
                    }
                    System.out.println("Finished callback");
                });


    }


}
