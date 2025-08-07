package com.example.gtk;

import com.example.command.WineCommandExecutorService;
import io.github.jwharm.javagi.base.GErrorException;
import io.quarkus.runtime.Startup;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.gnome.gio.Cancellable;
import org.gnome.gio.File;
import org.gnome.gtk.*;

import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
@Startup
public class MainWindow {
    private final Logger logger = Logger.getLogger(MainWindow.class.getName());

    @ConfigProperty(name = "gui.skip", defaultValue = "true")
    boolean skipGui;
    Application application;

    WineCommandExecutorService wineCommandExecutorService;

    @Inject
    public MainWindow(Application application, WineCommandExecutorService wineCommandExecutorService) {
        this.application = application;
        this.wineCommandExecutorService = wineCommandExecutorService;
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
        var createWineEnvironment = Button.withLabel("Hello world!");
        createWineEnvironment.onClicked(this::handleButton);

        box.append(createWineEnvironment);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        application.getActiveWindow().setChild(box);
    }

    private void handleButton() {
        FileDialog fileDialog = new FileDialog();
        fileDialog.setTitle("Select Wine Environment");
        fileDialog.selectFolder(application.getActiveWindow(), Cancellable.builder().build(),
                (sourceObject, res, data) -> {
                    try {
                        File result = fileDialog.selectFolderFinish(res);
                        System.out.println(result);
                        System.out.println(result.getPath());
                    } catch (GErrorException e) {
                        logger.log(Level.WARNING, "Selecting directory for wine environment creation failed: {0}", e);
                    }
                    System.out.println("Finished callback");
                });

//        final CreateWineEnvironmentCommand createWineEnvironmentCommand = new CreateWineEnvironmentCommand();
//        createWineEnvironmentCommand.setWinePrefix("");
//        wineCommandExecutorService.executeCreateWineEnvironment(createWineEnvironmentCommand);
    }

}
