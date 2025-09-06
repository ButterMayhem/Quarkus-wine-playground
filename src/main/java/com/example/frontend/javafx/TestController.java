package com.example.frontend.javafx;

import com.example.backend.command.WineCommandExecutorResource;
import com.example.backend.command.model.wine.request.*;
import com.example.backend.db.WineEnvironmentEntity;
import com.example.backend.db.WineEnvironmentResource;
import com.example.backend.translation.TranslationService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;

@ApplicationScoped
public class TestController implements Initializable {
    @FXML
    ListView<String> wineEnvironmentsList;
    @FXML
    Button addWineEnvironment;
    @FXML
    Button deleteWineEnvironment;
    @FXML
    Button manageDllOverrides;
    @FXML
    Button runExe;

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
        manageDllOverrides.setText(translationService.translate("ShowDllOverrides"));
        manageDllOverrides.setOnAction(event -> {
            showDllOverrideManagement();
        });
        runExe.setText(translationService.translate("RunExe"));
        runExe.setOnAction(event -> {
            runExe();
        });
        addWineEnvironment.setOnAction(_ -> {
            Dialog<String[]> dialog = new Dialog<>();
            dialog.setTitle(translationService.translate("AddWineEnvironment"));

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
            res.ifPresent(ress -> {
                commandExecutorResource.createEnvironment(new WineCreateEnvironmentRequest(ress[1], ress[0]));
                refreshWineEnvironments();
            });
        });
        refreshWineEnvironments();
    }


    private void refreshWineEnvironments() {
        ObservableList<String> observableList = FXCollections.observableArrayList();
        observableList.addAll(wineEnvironmentResource.get().stream().map(v -> v.wineEnvironmentName).toList());
        wineEnvironmentsList.setItems(observableList);
    }

    private void deleteWineEnvironment() {
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        final String wineEnvironmentName = wineEnvironmentsList.getSelectionModel().getSelectedItem();
        dialog.setTitle(translationService.translate("DeleteWineEnvironment") + " " + wineEnvironmentName);
        dialog.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                commandExecutorResource.deleteEnvironment(new WineCommandRequest(wineEnvironmentName
                ));
            }
        });
        refreshWineEnvironments();
    }

    private void addDllOverride(ListView<String> listView) {
        Stage newStage = new Stage();
        TextField nameField = new TextField();
        nameField.setPromptText(translationService.translate("SpecifyDllName"));

        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(commandExecutorResource.getDllOverrides().keySet());
        AtomicReference<String> selectedValue = new AtomicReference<>("");
        comboBox.valueProperty().addListener((_, _, newValue) -> {
            selectedValue.set(newValue);
        });
        Button cancelButton = new Button(translationService.translate("Cancel"));
        cancelButton.setOnAction(event -> {
            refreshDllOverrides(listView);
            newStage.close();
        });
        Button confirmButton = new Button(translationService.translate("Confirm"));
        confirmButton.setOnAction(_ -> {
            final String wineEnvironmentName = wineEnvironmentsList.getSelectionModel().getSelectedItem();
            commandExecutorResource.addDllOverride(new WineAddDllOverrideRequest(nameField.getText(),
                    selectedValue.get(),
                    wineEnvironmentName));
            refreshDllOverrides(listView);
            newStage.close();
        });
        HBox buttonLayout = new HBox(20);
        buttonLayout.getChildren().addAll(cancelButton, confirmButton);

        VBox popupLayout = new VBox(nameField, comboBox, buttonLayout);
        popupLayout.setPadding(new Insets(10));
        Scene popupScene = new Scene(popupLayout);
        newStage.setScene(popupScene);
        newStage.setTitle(translationService.translate("AddDllOverride"));
        newStage.show();
    }

    private void showDllOverrideManagement() {
        Stage newStage = new Stage();
        VBox popupLayout = new VBox(20);
        popupLayout.setPadding(new Insets(10));
        WineEnvironmentEntity wineEnvironmentEntity =
                wineEnvironmentResource.getSingle(wineEnvironmentsList.getSelectionModel().getSelectedItem());

        ListView<String> listView = new ListView<>();
        listView.getItems().addAll(wineEnvironmentEntity.dllOverrides);

        Button addDllOverrideButton = new Button(translationService.translate("AddDllOverride"));
        addDllOverrideButton.setOnAction(event -> {
            addDllOverride(listView);

        });
        Button deleteDllOverrideButton = new Button(translationService.translate("DeleteDllOverride"));
        deleteDllOverrideButton.setOnAction(_ -> {

            WineDeleteDllOverrideRequest deleteDllOverrideRequest =
                    new WineDeleteDllOverrideRequest(listView.getSelectionModel().getSelectedItem(),
                            wineEnvironmentEntity.wineEnvironmentName);
            commandExecutorResource.deleteDllOverride(deleteDllOverrideRequest);
            refreshDllOverrides(listView);
        });
        HBox hBox = new HBox(20);
        hBox.getChildren().addAll(addDllOverrideButton, deleteDllOverrideButton);

        popupLayout.getChildren().addAll(listView, hBox);
        newStage.setScene(new Scene(popupLayout, 200, 200));
        newStage.setTitle(translationService.translate("DllOverrideManagement"));
        newStage.show();
    }

    private void refreshDllOverrides(ListView<String> listView) {
        ObservableList<String> observableList = FXCollections.observableArrayList();
        observableList.addAll((wineEnvironmentResource.getSingle(wineEnvironmentsList.getSelectionModel().getSelectedItem()).dllOverrides));
        listView.setItems(observableList);
    }

    private void runExe() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(translationService.translate("RunExe"));

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(translationService.translate("RunExe"));
        File file = fileChooser.showOpenDialog(dialog.getOwner());

        commandExecutorResource.runExe(new WineRunExeRequest(List.of(), file.getAbsolutePath(),
                wineEnvironmentsList.getSelectionModel().getSelectedItem()));
    }
}
