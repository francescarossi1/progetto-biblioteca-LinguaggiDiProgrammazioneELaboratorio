package com.biblioteca.view;

import java.time.LocalDate;

import com.biblioteca.MainApp;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestito;
import com.biblioteca.model.Utente;

import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.util.StringConverter;

public class PrestitiOverviewController {

    @FXML private TextField txtFiltroPrestiti;
    @FXML private TableView<Prestito> tabellaPrestiti;
    @FXML private TableColumn<Prestito, String> colIsbn;
    @FXML private TableColumn<Prestito, String> colTitolo;
    @FXML private TableColumn<Prestito, String> colUtente;
    @FXML private TableColumn<Prestito, LocalDate> colDataInizio;
    @FXML private TableColumn<Prestito, LocalDate> colDataScadenza;

    @FXML private ComboBox<Libro> cmbLibriDisponibili;
    @FXML private ComboBox<Utente> cmbUtenti;
    @FXML private DatePicker dpInizio;
    @FXML private DatePicker dpScadenza;

    private MainApp mainApp;

    @FXML
    private void initialize() {
        // Collega le colonne alle JavaFX Properties di Prestito
        colIsbn.setCellValueFactory(cellData -> cellData.getValue().isbnLibroProperty());
        colTitolo.setCellValueFactory(cellData -> cellData.getValue().titoloLibroProperty());
        colUtente.setCellValueFactory(cellData -> cellData.getValue().nomeUtenteProperty());
        colDataInizio.setCellValueFactory(cellData -> cellData.getValue().dataInizioProperty());
        colDataScadenza.setCellValueFactory(cellData -> cellData.getValue().dataRestituzionePrevistaProperty());

        // Formattazione leggibile per la tendina dei libri disponibili
        cmbLibriDisponibili.setConverter(new StringConverter<>() {
            @Override
            public String toString(Libro l) {
                return l == null ? "" : l.getTitolo() + " (" + l.getIsbn() + ")";
            }
            @Override
            public Libro fromString(String string) { return null; }
        });

        // Formattazione leggibile per la tendina degli utenti registrati
        cmbUtenti.setConverter(new StringConverter<>() {
            @Override
            public String toString(Utente u) {
                return u == null ? "" : u.getNome() + " " + u.getCognome() + " (" + u.getIdUtente() + ")";
            }
            @Override
            public Utente fromString(String string) { return null; }
        });

        // Date predefinite (oggi -> +14 giorni)
        dpInizio.setValue(LocalDate.now());
        dpScadenza.setValue(LocalDate.now().plusDays(14));
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;

        // Filtro in tempo reale per utente, titolo o ISBN
        FilteredList<Prestito> prestitiFiltrati = new FilteredList<>(mainApp.getPrestitiData(), p -> true);
        txtFiltroPrestiti.textProperty().addListener((obs, vecchio, nuovo) -> {
            prestitiFiltrati.setPredicate(p -> {
                if (nuovo == null || nuovo.isBlank()) return true;
                String filtro = nuovo.toLowerCase();
                return p.getNomeUtente().toLowerCase().contains(filtro)
                    || p.getTitoloLibro().toLowerCase().contains(filtro)
                    || p.getIsbnLibro().toLowerCase().contains(filtro);
            });
        });
        tabellaPrestiti.setItems(prestitiFiltrati);

        // Collega la ComboBox direttamente alla lista osservabile degli utenti
        cmbUtenti.setItems(mainApp.getUtentiData());
        aggiornaComboLibriDisponibili();
    }

    private void aggiornaComboLibriDisponibili() {
        cmbLibriDisponibili.getItems().setAll(
            mainApp.getLibriData().filtered(Libro::isDisponibile)
        );
    }

    @FXML
    private void registraPrestito() {
        Libro libroScelto = cmbLibriDisponibili.getValue();
        Utente utenteScelto = cmbUtenti.getValue();
        LocalDate inizio = dpInizio.getValue();
        LocalDate scadenza = dpScadenza.getValue();

        if (libroScelto == null || utenteScelto == null || inizio == null || scadenza == null || scadenza.isBefore(inizio)) {
            Alert alert = new Alert(AlertType.ERROR);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle("Dati non validi");
            alert.setHeaderText("Impossibile registrare il prestito");
            alert.setContentText("Seleziona un libro disponibile, un utente registrato e verifica che le date siano coerenti.");
            alert.showAndWait();
            return;
        }

        // Formatta il nominativo completo dell'utente selezionato
        String nominativoUtente = utenteScelto.getNome() + " " + utenteScelto.getCognome() + " (" + utenteScelto.getIdUtente() + ")";

        libroScelto.setDisponibile(false);
        mainApp.getPrestitiData().add(
            new Prestito(libroScelto.getIsbn(), libroScelto.getTitolo(), nominativoUtente, inizio, scadenza)
        );

        // Segnala le modifiche non salvate e resetta i controlli
        mainApp.setModificheNonSalvate(true);
        cmbUtenti.setValue(null);
        cmbLibriDisponibili.setValue(null);
        aggiornaComboLibriDisponibili();
    }

    @FXML
    private void restituisciLibro() {
        Prestito selezionato = tabellaPrestiti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Alert alert = new Alert(AlertType.WARNING);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle("Nessuna selezione");
            alert.setHeaderText("Nessun prestito selezionato");
            alert.setContentText("Seleziona un prestito attivo dalla tabella.");
            alert.showAndWait();
            return;
        }

        mainApp.getLibriData().stream()
            .filter(l -> l.getIsbn().equalsIgnoreCase(selezionato.getIsbnLibro()))
            .findFirst()
            .ifPresent(l -> l.setDisponibile(true));

        mainApp.getPrestitiData().remove(selezionato);
        mainApp.setModificheNonSalvate(true);
        aggiornaComboLibriDisponibili();
    }
}