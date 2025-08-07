package com.example.gtk;

import com.example.translation.TranslationService;
import org.gnome.gtk.*;

public class GtkNotification {
    public static void createGtkNotification(String content, TranslationService translationService) {
        var box = Box.builder().setOrientation(Orientation.VERTICAL).build();

        Window window = new Window();
        window.setTitle(translationService.translate("Notification"));
        window.setChild(box);
        Label label = new Label(content);
        box.append(label);

        Button confirmButton = Button.withLabel(translationService.translate("Confirm"));
        confirmButton.onClicked(window::close);
        box.append(confirmButton);

        window.setVisible(true);
    }
}
