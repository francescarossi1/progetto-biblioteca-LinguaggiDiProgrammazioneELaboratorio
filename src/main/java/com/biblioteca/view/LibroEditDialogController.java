package com.biblioteca.view;

import com.biblioteca.MainApp;
import com.biblioteca.model.Libro;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LibroEditDialogController {

    @FXML
    private TextField isbnField;
    @FXML
    private TextField titoloField;
    @FXML
    private TextField autoreField;
    @FXML
    private TextField annoField;
    @FXML
    private TextField genereField;

    private Stage dialogStage;
    private MainApp mainApp;
    private Libro libro;
    private String isbnOriginale;
    private boolean okClicked = false;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
        this.isbnOriginale = libro.getIsbn();

        isbnField.setText(libro.getIsbn());
        titoloField.setText(libro.getTitolo());
        autoreField.setText(libro.getAutore());
        annoField.setText(Integer.toString(libro.getAnnoPubblicazione()));
        genereField.setText(libro.getGenere());
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            libro.setIsbn(isbnField.getText().trim());
            libro.setTitolo(titoloField.getText().trim());
            libro.setAutore(autoreField.getText().trim());
            libro.setAnnoPubblicazione(Integer.parseInt(annoField.getText().trim()));
            libro.setGenere(genereField.getText().trim());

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
        String nuovoIsbn = (isbnField.getText() == null) ? "" : isbnField.getText().trim();

        if (nuovoIsbn.isEmpty()) {
            errorMessage += "Codice ISBN non valido!\n";
        } else if (mainApp != null && !nuovoIsbn.equalsIgnoreCase(isbnOriginale)) {
            // Controllo ISBN duplicato
            boolean duplicato = mainApp.getLibriData().stream()
                    .anyMatch(l -> l.getIsbn().equalsIgnoreCase(nuovoIsbn));

            if (duplicato) {
                errorMessage += "Codice ISBN già presente nel catalogo!\n";
            }

            // Controllo prestito attivo
            boolean inPrestito = mainApp.getPrestitiData().stream()
                    .anyMatch(p -> p.getIsbnLibro().equalsIgnoreCase(isbnOriginale));

            if (inPrestito) {
                errorMessage += "Impossibile modificare l'ISBN di un libro attualmente in prestito!\n";
            }
        }

        if (titoloField.getText() == null || titoloField.getText().trim().isEmpty()) {
            errorMessage += "Titolo non valido!\n";
        }
        if (autoreField.getText() == null || autoreField.getText().trim().isEmpty()) {
            errorMessage += "Autore non valido!\n";
        }
        if (annoField.getText() == null || annoField.getText().trim().isEmpty()) {
            errorMessage += "Anno di pubblicazione non valido!\n";
        } else {
            try {
                Integer.parseInt(annoField.getText().trim());
            } catch (NumberFormatException e) {
                errorMessage += "L'anno deve essere un numero intero!\n";
            }
        }
        if (genereField.getText() == null || genereField.getText().trim().isEmpty()) {
            errorMessage += "Genere non valido!\n";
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