package com.biblioteca;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.prefs.Preferences;

import com.biblioteca.model.BibliotecaWrapper;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestito;
import com.biblioteca.model.Utente;
import com.biblioteca.view.LibriOverviewController;
import com.biblioteca.view.LibroEditDialogController;
import com.biblioteca.view.PrestitiOverviewController;
import com.biblioteca.view.ReportOverviewController;
import com.biblioteca.view.RootLayoutController;
import com.biblioteca.view.UtenteEditDialogController;
import com.biblioteca.view.UtentiOverviewController;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage primaryStage;
    private BorderPane rootLayout;

    // Liste osservabili centrali (come personData nelle slide)
    private final ObservableList<Libro> libriData = FXCollections.observableArrayList();
    private final ObservableList<Prestito> prestitiData = FXCollections.observableArrayList();
    private final ObservableList<Utente> utentiData = FXCollections.observableArrayList();

    // Flag per sapere se ci sono modifiche non ancora salvate su file
    private boolean modificheNonSalvate = false;

    public MainApp() {
        // I dati verranno caricati dal file JSON in initRootLayout()
    }

    public ObservableList<Libro> getLibriData() {
        return libriData;
    }

    public ObservableList<Prestito> getPrestitiData() {
        return prestitiData;
    }

    public ObservableList<Utente> getUtentiData() {
        return utentiData;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public boolean hasModificheNonSalvate() {
        return modificheNonSalvate;
    }

    /**
     * Imposta lo stato delle modifiche non salvate e aggiorna l'asterisco '*' nel
     * titolo della finestra.
     */
    public void setModificheNonSalvate(boolean modificheNonSalvate) {
        this.modificheNonSalvate = modificheNonSalvate;
        aggiornaTitoloFinestra(getBibliotecaFilePath());
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Biblioteca");

        // Intercetta il clic sulla 'X' della finestra
        this.primaryStage.setOnCloseRequest(event -> {
            event.consume(); // Blocca la chiusura immediata per chiedere conferma
            gestisciUscita();
        });

        initRootLayout();
        showLibriOverview();
    }

    /**
     * Inizializza il RootLayout e carica automaticamente l'ultimo file JSON aperto
     * (oppure il file "libri.json" predefinito nella cartella del progetto).
     */
    public void initRootLayout() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/RootLayout.fxml"));
            rootLayout = loader.load();

            Scene scene = new Scene(rootLayout);
            primaryStage.setScene(scene);

            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(650);

            RootLayoutController controller = loader.getController();
            controller.setMainApp(this);

            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 1. Controlla se nelle Preferences c'è già un file JSON salvato
        File file = getBibliotecaFilePath();

        // 2. Se è il primo avvio, punta automaticamente a "libri.json" nella root del progetto
        if (file == null || !file.exists()) {
            File defaultFile = new File("libri.json");
            if (defaultFile.exists()) {
                file = defaultFile;
            }
        }

        // 3. Carica i dati dal JSON trovato e aggiorna il titolo della finestra
        if (file != null && file.exists()) {
            loadBibliotecaDataFromFile(file);
        }
    }

    /**
     * Mostra la schermata principale del catalogo libri al centro del RootLayout.
     */
    public void showLibriOverview() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/LibriOverview.fxml"));
            VBox libriOverview = loader.load();

            rootLayout.setCenter(libriOverview);

            LibriOverviewController controller = loader.getController();
            controller.setMainApp(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Mostra la schermata di gestione degli utenti al centro del RootLayout.
     */
    public void showUtentiOverview() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/UtentiOverview.fxml"));
            VBox utentiOverview = loader.load();

            rootLayout.setCenter(utentiOverview);

            UtentiOverviewController controller = loader.getController();
            controller.setMainApp(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Mostra la schermata di gestione dei prestiti attivi al centro del RootLayout.
     */
    public void showPrestitiOverview() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/PrestitiOverview.fxml"));
            VBox prestitiOverview = loader.load();

            rootLayout.setCenter(prestitiOverview);

            PrestitiOverviewController controller = loader.getController();
            controller.setMainApp(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Mostra la schermata dei report al centro del RootLayout.
     */
    public void showReportOverview() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/ReportOverview.fxml"));
            VBox reportOverview = loader.load();

            rootLayout.setCenter(reportOverview);

            ReportOverviewController controller = loader.getController();
            controller.setMainApp(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Apre la finestra modale per creare o modificare un Libro.
     */
    public boolean showLibroEditDialog(Libro libro) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/LibroEditDialog.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Dettagli Libro");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            LibroEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setMainApp(this);
            controller.setLibro(libro);

            dialogStage.showAndWait();
            return controller.isOkClicked();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Apre la finestra modale per creare o modificare un Utente.
     */
    public boolean showUtenteEditDialog(Utente utente) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(MainApp.class.getResource("view/UtenteEditDialog.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Dettagli Utente");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            UtenteEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setMainApp(this);
            controller.setUtente(utente);

            dialogStage.showAndWait();
            return controller.isOkClicked();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Se ci sono modifiche non salvate, chiede all'utente se salvarle prima di
     * svuotare i dati, aprire un altro file o chiudere l'app.
     * Restituisce true se l'operazione può proseguire, false se è stata annullata.
     */
    public boolean confermaScartoModifiche() {
        if (!modificheNonSalvate) {
            return true;
        }

        ButtonType btnSalva = new ButtonType("Salva prima");
        ButtonType btnIgnora = new ButtonType("Continua senza salvare");
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.initOwner(primaryStage);
        alert.setTitle("Modifiche non salvate");
        alert.setHeaderText("Ci sono modifiche non ancora salvate.");
        alert.setContentText("Vuoi salvare il file corrente prima di procedere?");
        alert.getButtonTypes().setAll(btnSalva, btnIgnora, btnAnnulla);

        Optional<ButtonType> scelta = alert.showAndWait();
        if (scelta.isPresent()) {
            if (scelta.get() == btnSalva) {
                File fileCorrente = getBibliotecaFilePath();
                if (fileCorrente != null) {
                    saveBibliotecaDataToFile(fileCorrente);
                } else {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("Json files (*.json)", "*.json")
                    );
                    File nuovoFile = fileChooser.showSaveDialog(primaryStage);
                    if (nuovoFile == null) {
                        return false;
                    }
                    if (!nuovoFile.getPath().endsWith(".json")) {
                        nuovoFile = new File(nuovoFile.getPath() + ".json");
                    }
                    saveBibliotecaDataToFile(nuovoFile);
                }
                return true;
            } else if (scelta.get() == btnIgnora) {
                return true;
            }
        }
        return false;
    }

    /**
     * Controlla se ci sono modifiche non salvate prima di chiudere l'applicazione.
     */
    public void gestisciUscita() {
        if (confermaScartoModifiche()) {
            primaryStage.close();
        }
    }

    // =========================================================
    // PREFERENCES E PERSISTENZA JSON CON JACKSON (Parte 3)
    // =========================================================

    public File getBibliotecaFilePath() {
        Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
        String filePath = prefs.get("filePath", null);
        return (filePath != null) ? new File(filePath) : null;
    }

    public void setBibliotecaFilePath(File file) {
        Preferences prefs = Preferences.userNodeForPackage(MainApp.class);
        if (file != null) {
            prefs.put("filePath", file.getPath());
        } else {
            prefs.remove("filePath");
        }
        aggiornaTitoloFinestra(file);
    }

    private void aggiornaTitoloFinestra(File file) {
        if (primaryStage == null)
            return;
        String asterisco = modificheNonSalvate ? " *" : "";
        if (file != null) {
            primaryStage.setTitle("BookManager - " + file.getName() + asterisco);
        } else {
            primaryStage.setTitle("BookManager" + asterisco);
        }
    }

    public void loadBibliotecaDataFromFile(File file) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            BibliotecaWrapper wrapper = mapper.readValue(file, BibliotecaWrapper.class);
            libriData.setAll(wrapper.getLibri());
            prestitiData.setAll(wrapper.getPrestiti());

            if (wrapper.getUtenti() != null) {
                utentiData.setAll(wrapper.getUtenti());
            } else {
                utentiData.clear();
            }

            this.modificheNonSalvate = false;
            setBibliotecaFilePath(file);
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(AlertType.ERROR);
            alert.initOwner(primaryStage);
            alert.setTitle("Errore");
            alert.setHeaderText("Impossibile caricare i dati");
            alert.setContentText("Impossibile caricare i dati dal file:\n" + file.getPath());
            alert.showAndWait();
        }
    }

    public void saveBibliotecaDataToFile(File file) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
            mapper.registerModule(new JavaTimeModule());

            BibliotecaWrapper wrapper = new BibliotecaWrapper();
            wrapper.setLibri(libriData);
            wrapper.setUtenti(utentiData);
            wrapper.setPrestiti(prestitiData);

            mapper.writeValue(file, wrapper);
            this.modificheNonSalvate = false;
            setBibliotecaFilePath(file);
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(AlertType.ERROR);
            alert.initOwner(primaryStage);
            alert.setTitle("Errore");
            alert.setHeaderText("Impossibile salvare i dati");
            alert.setContentText("Impossibile salvare i dati nel file:\n" + file.getPath());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}