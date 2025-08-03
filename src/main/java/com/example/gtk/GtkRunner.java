package com.example.gtk;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.gnome.gio.ApplicationFlags;
import org.gnome.gtk.Application;
import org.gnome.gtk.ApplicationWindow;
import org.gnome.gtk.Window;

import java.util.concurrent.CompletableFuture;

@ApplicationScoped
public class GtkRunner {
    @ConfigProperty(name = "gui.skip", defaultValue = "true")
    boolean skipGui;
    @Produces
    Application app;
    @Produces
    Window window;

    public void onStart(@Observes StartupEvent ev) {
        if (skipGui) {
            return;
        }
        app = new Application("my.example.HelloApp", ApplicationFlags.DEFAULT_FLAGS);
        app.onActivate(this::activate);
        app.onWindowRemoved(this::onWindowRemovedHandler);
        CompletableFuture.runAsync(() -> app.run(null));
    }

    public void activate() {
        this.window = new ApplicationWindow(app);
        window.setTitle("GTK from Java");
        window.setDefaultSize(600, 600);

        window.present();
    }


    private void onWindowRemovedHandler(Window window) {
        if (window.equals(this.window)) {
            app.quit();
            System.exit(0);
        }
    }

}
