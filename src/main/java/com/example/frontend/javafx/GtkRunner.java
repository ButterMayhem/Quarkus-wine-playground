package com.example.frontend.javafx;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URL;

@ApplicationScoped
public class GtkRunner extends Application {
    @ConfigProperty(name = "gui.skip", defaultValue = "true")
    boolean skipGui;
    @Produces
    private static Scene scene;

    public void onStart(@Observes StartupEvent ev) {
        if (skipGui) {
            return;
        }
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {
        final URL resource = GtkRunner.class.getResource("/test.fxml");
        FXMLLoader fxmlLoader = new FXMLLoader(resource);
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        Platform.exit();
        System.exit(0);
    }
}
