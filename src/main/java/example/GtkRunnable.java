package example;

import org.gnome.gio.ApplicationFlags;
import org.gnome.gtk.*;

import java.util.concurrent.CompletableFuture;

public class GtkRunnable implements Runnable {
    private Application app;
    private Window window;

    public void activate() {
        this.window = new ApplicationWindow(app);
        window.setTitle("GTK from Java");
        window.setDefaultSize(300, 200);

        var box = Box.builder()
                .setOrientation(Orientation.VERTICAL)
                .setHalign(Align.CENTER)
                .setValign(Align.CENTER)
                .build();
        var button = Button.withLabel("Hello world!");
        button.onClicked(this::handleButton);

        box.append(button);
        window.setChild(box);
        window.present();
    }

    private void handleButton() {
        System.out.println("Hello world!");
    }

    private void onWindowRemovedHandler(Window window) {
        if (window.equals(this.window)) {
            CompletableFuture.runAsync(() -> {
                System.exit(0);
            });
        }
    }

    @Override
    public void run() {
        app = new Application("my.example.HelloApp", ApplicationFlags.DEFAULT_FLAGS);
        app.onActivate(this::activate);
        app.onWindowRemoved(this::onWindowRemovedHandler);
        app.run(null);

    }
}
