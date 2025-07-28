package com.example.gtk;

import io.quarkus.runtime.Startup;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.gnome.gtk.*;

@ApplicationScoped
@Startup
public class MainWindow {
    @ConfigProperty(name = "gui.skip", defaultValue = "true")
    boolean skipGui;
    @Inject
    Application application;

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
        var button = Button.withLabel("Hello world!");
        button.onClicked(this::handleButton);

        box.append(button);
        application.getActiveWindow().setChild(box);
    }

    private void handleButton() {
        System.out.println("Hello world!");
    }

}
