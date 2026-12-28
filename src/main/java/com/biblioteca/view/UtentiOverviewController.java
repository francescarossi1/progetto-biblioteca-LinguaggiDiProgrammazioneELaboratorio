package com.biblioteca.view;

import com.biblioteca.MainApp;
import com.biblioteca.model.Utente;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

public class UtentiOverviewController {

    @FXML
    private TextField txtRicercaUtenti;
    @FXML
    private TableView<Utente> tabellaUtenti;
    @FXML
    private TableColumn<Utente, String> colId;
    @FXML
    private TableColumn<Utente, String> colNome;
    @FXML
    private TableColumn<Utente, String> colCognome;
    @FXML
    private TableColumn<Utente, String> colEmail;
    @FXML
    private TableColumn<Utente, String> colTelefono;

    private MainApp mainApp;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(cellData -> cellData.getValue().idUtenteProperty());
        colNome.setCellValueFactory(cellData -> cellData.getValue().nomeProperty());
        colCognome.setCellValueFactory(cellData -> cellData.getValue().cognomeProperty());
        colEmail.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        colTelefono.setCellValueFactory(cellData -> cellData.getValue().telefonoProperty());
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;

        FilteredList<Utente> listaFiltrata = new FilteredList<>(mainApp.getUtentiData(), p -> true);
        txtRicercaUtenti.textProperty().addListener((obs, vecchio, nuovo) -> {
            listaFiltrata.setPredicate(utente -> {
                if (nuovo == null || nuovo.isBlank())
                    return true;
                String filtro = nuovo.toLowerCase();
                return utente.getIdUtente().toLowerCase().contains(filtro)
                        || utente.getNome().toLowerCase().contains(filtro)
                        || utente.getCognome().toLowerCase().contains(filtro)
                        || utente.getEmail().toLowerCase().contains(filtro)
                        || utente.getTelefono().toLowerCase().contains(filtro);
            });
        });
        tabellaUtenti.setItems(listaFiltrata);
    }

    @FXML
    private void handleNewUtente() {
        Utente tempUtente = new Utente();
        boolean okClicked = mainApp.showUtenteEditDialog(tempUtente);
        if (okClicked) {
            mainApp.getUtentiData().add(tempUtente);
            mainApp.setModificheNonSalvate(true);
        }
    }

    @FXML
    private void handleEditUtente() {
        Utente selezionato = tabellaUtenti.getSelectionModel().getSelectedItem();
        if (selezionato != null) {
            boolean okClicked = mainApp.showUtenteEditDialog(selezionato);
            if (okClicked) {
                mainApp.setModificheNonSalvate(true);
            }
        } else {
            mostraAvvisoSelezione();
        }
    }

   

    private void mostraAvvisoSelezione() {
        Alert alert = new Alert(AlertType.WARNING);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("Nessuna selezione");
        alert.setHeaderText("Nessun utente selezionato");
        alert.setContentText("Seleziona prima un utente nella tabella.");
        alert.showAndWait();
    }

    @FXML
    private void handleDeleteUtente() {
        Utente selezionato = tabellaUtenti.getSelectionModel().getSelectedItem();
        if (selezionato != null) {
            boolean haPrestiti = mainApp.getPrestitiData().stream()
                    .anyMatch(p -> p.getNomeUtente().contains("(" + selezionato.getIdUtente() + ")"));
            if (haPrestiti) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.initOwner(mainApp.getPrimaryStage());
                alert.setTitle("Operazione non consentita");
                alert.setHeaderText("Impossibile eliminare l'utente");
                alert.setContentText("L'utente ha ancora libri in prestito.");
                alert.showAndWait();
                return;
            }
            mainApp.getUtentiData().remove(selezionato);
            mainApp.setModificheNonSalvate(true);
        } else {
            mostraAvvisoSelezione();
        }
    }

}