package com.biblioteca.view;

import com.biblioteca.MainApp;
import com.biblioteca.model.Utente;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class UtenteEditDialogController {

    @FXML
    private TextField idField;
    @FXML
    private TextField nomeField;
    @FXML
    private TextField cognomeField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField telefonoField;

    private Stage dialogStage;
    private MainApp mainApp;
    private Utente utente;
    private String idOriginale;
    private boolean okClicked = false;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    public void setUtente(Utente utente) {
        this.utente = utente;
        this.idOriginale = utente.getIdUtente();

        idField.setText(utente.getIdUtente());
        nomeField.setText(utente.getNome());
        cognomeField.setText(utente.getCognome());
        emailField.setText(utente.getEmail());
        telefonoField.setText(utente.getTelefono());
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            utente.setIdUtente(idField.getText().trim());
            utente.setNome(nomeField.getText().trim());
            utente.setCognome(cognomeField.getText().trim());
            utente.setEmail(emailField.getText().trim());
            utente.setTelefono(telefonoField.getText().trim());

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";
        String nuovoId = (idField.getText() == null) ? "" : idField.getText().trim();

        if (nuovoId.isEmpty()) {
            errorMessage += "ID Tessera non valido!\n";
        } else if (mainApp != null && !nuovoId.equalsIgnoreCase(idOriginale)) {

            // Controllo ID duplicato
            boolean duplicato = mainApp.getUtentiData().stream()
                    .anyMatch(u -> u.getIdUtente().equalsIgnoreCase(nuovoId));

            if (duplicato) {
                errorMessage += "ID Tessera già assegnato a un altro utente!\n";
            }

            // Controllo prestiti attivi
            boolean haPrestiti = mainApp.getPrestitiData().stream()
                    .anyMatch(p -> p.getNomeUtente().endsWith("(" + idOriginale + ")"));

            if (haPrestiti) {
                errorMessage += "Impossibile modificare l'ID di un utente con prestiti attivi!\n";
            }
        }

        if (nomeField.getText() == null || nomeField.getText().trim().isEmpty()) {
            errorMessage += "Nome non valido!\n";
        }
        if (cognomeField.getText() == null || cognomeField.getText().trim().isEmpty()) {
            errorMessage += "Cognome non valido!\n";
        }
        if (emailField.getText() == null || !emailField.getText().trim().contains("@")) {
            errorMessage += "Email non valida!\n";
        }
        if (telefonoField.getText() == null || telefonoField.getText().trim().isEmpty()) {
            errorMessage += "Numero di telefono non valido!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Campi non validi");
            alert.setHeaderText("Correggi i campi errati");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}