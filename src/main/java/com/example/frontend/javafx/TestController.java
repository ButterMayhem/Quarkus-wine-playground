package com.example.frontend.javafx;

import com.example.backend.command.WineCommandExecutorResource;
import com.example.backend.command.model.wine.request.WineCommandRequest;
import com.example.backend.db.WineEnvironmentResource;
import com.example.backend.translation.TranslationService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

@ApplicationScoped
public class TestController implements Initializable {
    @FXML
    ListView<String> wineEnvironmentsList;
    @FXML
    Button addWineEnvironment;
    @FXML
    Button deleteWineEnvironment;

    TranslationService translationService = CDI.current().select(TranslationService.class).get();
    WineEnvironmentResource wineEnvironmentResource = CDI.current().select(WineEnvironmentResource.class).get();
    WineCommandExecutorResource commandExecutorResource = CDI.current().select(WineCommandExecutorResource.class).get();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        addWineEnvironment.setText(translationService.translate("AddWineEnvironment"));
        deleteWineEnvironment.setText(translationService.translate("DeleteWineEnvironment"));
        deleteWineEnvironment.setOnAction(event -> {
            deleteWineEnvironment();
        });
        addWineEnvironment.setOnAction(_ -> {
            Dialog<String[]> dialog = new Dialog<>();
            dialog.setTitle(translationService.translate("AddWineEnvironment"));
            //dialog.setHeaderText("Provide a name and select a file path");

            ButtonType okType = ButtonType.OK;
            dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

            TextField nameField = new TextField();
            nameField.setPromptText(translationService.translate("SpecifyNameOfNewWineEnvironment"));

            TextField pathField = new TextField();
            pathField.setPromptText(translationService.translate("SpecifyPathToNewWineEnvironment"));
            pathField.setPrefColumnCount(30);
            Button browse = new Button();
            browse.setText(translationService.translate("SelectPath"));
            browse.setOnAction(e -> {
                DirectoryChooser chooser = new DirectoryChooser();
                chooser.setTitle(translationService.translate("SelectPath"));
                File picked = chooser.showDialog(dialog.getOwner());
                if (picked != null) pathField.setText(picked.getAbsolutePath());
            });

            HBox pathBox = new HBox(8, pathField, browse);
            HBox.setHgrow(pathField, Priority.ALWAYS);

            VBox content = new VBox(10,
                    new Label(translationService.translate("WineEnvironmentName")), nameField,
                    new Label(translationService.translate("WineEnvironmentPath")), pathBox);
            content.setPadding(new Insets(10));
            dialog.getDialogPane().setContent(content);
            dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

            dialog.setResultConverter(bt -> {
                if (bt == okType) {
                    return new String[]{nameField.getText().trim(), pathField.getText().trim()};
                }
                return null;
            });

            Optional<String[]> res = dialog.showAndWait();
            res.ifPresent(arr -> {
                commandExecutorResource.createEnvironment(new WineCommandRequest(arr[0], arr[1]));
                refreshWineEnvironments();
            });
        });
        refreshWineEnvironments();
//        createButton.setOnAction(_ -> {
//            try {
//                CDI.current().select(WineCommandExecutorResource.class).get().createEnvironment(new WineCommandRequest
//                 (Files.createTempDirectory("abcd").toString()));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        });

    }

    private void refreshWineEnvironments() {
        ObservableList<String> observableList = FXCollections.observableArrayList();
        observableList.addAll(wineEnvironmentResource.get().stream().map(v -> v.wineEnvironmentName).toList());
        observableList.add("abc");
        observableList.add("def");
        wineEnvironmentsList.setItems(observableList);
    }

    private void deleteWineEnvironment() {
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        final String wineEnvironmentName = wineEnvironmentsList.getSelectionModel().getSelectedItem();
        dialog.setTitle(translationService.translate("DeleteWineEnvironment") + " " + wineEnvironmentName);
        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                commandExecutorResource.deleteEnvironment(new WineCommandRequest(wineEnvironmentName, ""
                ));
            }
        });
        refreshWineEnvironments();
    }
}
