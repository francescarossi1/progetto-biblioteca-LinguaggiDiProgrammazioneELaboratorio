package com.biblioteca.view;

import com.biblioteca.MainApp;
import com.biblioteca.model.Libro;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

public class LibriOverviewController {

    @FXML
    private TextField txtRicerca;
    @FXML
    private TableView<Libro> tabellaLibri;
    @FXML
    private TableColumn<Libro, String> colIsbn;
    @FXML
    private TableColumn<Libro, String> colTitolo;
    @FXML
    private TableColumn<Libro, String> colAutore;
    @FXML
    private TableColumn<Libro, Integer> colAnno;
    @FXML
    private TableColumn<Libro, String> colGenere;
    @FXML
    private TableColumn<Libro, Boolean> colDisponibile;

    private MainApp mainApp;

    @FXML
    private void initialize() {
        // Lambda con JavaFX Properties (come richiesto da Parte 2 delle slide)
        colIsbn.setCellValueFactory(cellData -> cellData.getValue().isbnProperty());
        colTitolo.setCellValueFactory(cellData -> cellData.getValue().titoloProperty());
        colAutore.setCellValueFactory(cellData -> cellData.getValue().autoreProperty());
        colAnno.setCellValueFactory(cellData -> cellData.getValue().annoPubblicazioneProperty().asObject());
        colGenere.setCellValueFactory(cellData -> cellData.getValue().genereProperty());
        colDisponibile.setCellValueFactory(cellData -> cellData.getValue().disponibileProperty());

        // Badge colorato per lo stato
        colDisponibile.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean disponibile, boolean empty) {
                super.updateItem(disponibile, empty);
                if (empty || disponibile == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(disponibile ? "Disponibile" : "In prestito");
                    badge.setStyle(disponibile
                            ? "-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12; -fx-font-size: 11.5px;"
                            : "-fx-background-color: #FEF3C7; -fx-text-fill: #B45309; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12; -fx-font-size: 11.5px;");
                    setGraphic(badge);
                    setText(null);
                }
            }
        });
    }

    /**
     * Chiamato da MainApp per collegare la lista osservabile e la ricerca.
     */
    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;

        FilteredList<Libro> listaFiltrata = new FilteredList<>(mainApp.getLibriData(), p -> true);
        txtRicerca.textProperty().addListener((obs, vecchio, nuovo) -> {
            listaFiltrata.setPredicate(libro -> {
                if (nuovo == null || nuovo.isBlank())
                    return true;
                String filtro = nuovo.toLowerCase();
                return libro.getIsbn().toLowerCase().contains(filtro)
                        || libro.getTitolo().toLowerCase().contains(filtro)
                        || libro.getAutore().toLowerCase().contains(filtro)
                        || libro.getGenere().toLowerCase().contains(filtro);
            });
        });
        tabellaLibri.setItems(listaFiltrata);
    }

    @FXML
    private void handleNewLibro() {
        Libro tempLibro = new Libro();
        boolean okClicked = mainApp.showLibroEditDialog(tempLibro);
        if (okClicked) {
            mainApp.getLibriData().add(tempLibro);
            mainApp.setModificheNonSalvate(true); // Segnala che ci sono dati da salvare
        }
    }

    @FXML
    private void handleEditLibro() {
        Libro selezionato = tabellaLibri.getSelectionModel().getSelectedItem();
        if (selezionato != null) {
            boolean okClicked = mainApp.showLibroEditDialog(selezionato);
            if (okClicked) {
                mainApp.setModificheNonSalvate(true); // Segnala che il libro è stato modificato
            }
        } else {
            mostraAvvisoSelezione();
        }
    }

    @FXML
    private void handleDeleteLibro() {
        Libro selezionato = tabellaLibri.getSelectionModel().getSelectedItem();
        if (selezionato != null) {
            boolean inPrestito = !selezionato.isDisponibile() || mainApp.getPrestitiData().stream()
                    .anyMatch(p -> p.getIsbnLibro().equalsIgnoreCase(selezionato.getIsbn()));

            if (inPrestito) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.initOwner(mainApp.getPrimaryStage());
                alert.setTitle("Operazione non consentita");
                alert.setHeaderText("Impossibile eliminare il libro");
                alert.setContentText("Il libro è attualmente in prestito. Registra prima la restituzione.");
                alert.showAndWait();
                return;
            }

            mainApp.getLibriData().remove(selezionato);
            mainApp.setModificheNonSalvate(true);
        } else {
            mostraAvvisoSelezione();
        }
    }

    private void mostraAvvisoSelezione() {
        Alert alert = new Alert(AlertType.WARNING);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("Nessuna selezione");
        alert.setHeaderText("Nessun libro selezionato");
        alert.setContentText("Seleziona prima un libro nella tabella.");
        alert.showAndWait();
    }
}