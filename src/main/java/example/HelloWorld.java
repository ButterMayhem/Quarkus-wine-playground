package example;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.concurrent.CompletableFuture;

@ApplicationScoped
public class HelloWorld {
    @ConfigProperty(name = "gui.skip", defaultValue = "true")
    boolean skipGui;

    //
    //
    public void onStart(@Observes StartupEvent ev) {
        if (skipGui) {
            System.out.println("Skipping GUI");
        } else {
            CompletableFuture.runAsync(new GtkRunnable());
        }
        System.out.println("testik");
    }

}
