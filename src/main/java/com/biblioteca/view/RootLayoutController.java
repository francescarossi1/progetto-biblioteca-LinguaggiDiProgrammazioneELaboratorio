package com.biblioteca.view;

import java.io.File;
import com.biblioteca.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;

public class RootLayoutController {

    private MainApp mainApp;

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    // --- Navigazione Sidebar ---
    @FXML
    private void apriGestioneLibri() {
        mainApp.showLibriOverview();
    }

    @FXML
    private void apriGestionePrestiti() {
        mainApp.showPrestitiOverview();
    }

    @FXML
    private void apriGestioneUtenti() {
        mainApp.showUtentiOverview();
    }

    @FXML
    private void apriReport() {
        mainApp.showReportOverview();
    }

    // --- Azioni MenuBar (Parte 3 delle slide) ---
    @FXML
    private void handleNew() {
        if (!mainApp.confermaScartoModifiche()) {
            return;
        }
        mainApp.getLibriData().clear();
        mainApp.getPrestitiData().clear();
        mainApp.getUtentiData().clear();
        mainApp.setModificheNonSalvate(false);
        mainApp.setBibliotecaFilePath(null);
        mainApp.showLibriOverview();
    }

    @FXML
    private void handleOpen() {
        if (!mainApp.confermaScartoModifiche()) {
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Apri file JSON");
        File cartellaIniziale = new File(System.getProperty("user.dir"));
        if (cartellaIniziale.exists()) {
            fileChooser.setInitialDirectory(cartellaIniziale);
        }
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Json files (*.json)", "*.json");
        fileChooser.getExtensionFilters().add(extFilter);

        File file = fileChooser.showOpenDialog(mainApp.getPrimaryStage());
        if (file != null) {
            mainApp.loadBibliotecaDataFromFile(file);
            mainApp.showLibriOverview();
        }
    }

    @FXML
    private void handleSave() {
        File bibliotecaFile = mainApp.getBibliotecaFilePath();
        if (bibliotecaFile != null) {
            mainApp.saveBibliotecaDataToFile(bibliotecaFile);
        } else {
            handleSaveAs();
        }
    }

    @FXML
    private void handleSaveAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva file JSON");
        File cartellaIniziale = new File(System.getProperty("user.dir"));
        if (cartellaIniziale.exists()) {
            fileChooser.setInitialDirectory(cartellaIniziale);
        }
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Json files (*.json)", "*.json");
        fileChooser.getExtensionFilters().add(extFilter);

        File file = fileChooser.showSaveDialog(mainApp.getPrimaryStage());
        if (file != null) {
            if (!file.getPath().endsWith(".json")) {
                file = new File(file.getPath() + ".json");
            }
            mainApp.saveBibliotecaDataToFile(file);
        }
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("BookManager - Informazioni");
        alert.setHeaderText("Informazioni");
        alert.setContentText("Progetto Biblioteca - JavaFX & Maven\nAutori: Beccari Matteo e Rossi Francesca");
        alert.showAndWait();
    }

    @FXML
    private void handleExit() {
        mainApp.gestisciUscita();
    }
}