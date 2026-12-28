package com.biblioteca.view;

import java.util.Comparator;
import java.util.stream.Collectors;

import com.biblioteca.MainApp;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestito;
import com.biblioteca.util.DateUtil;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class ReportOverviewController {

    @FXML private TableView<Prestito> prestitiTable;
    @FXML private TableColumn<Prestito, String> isbnPrestitoCol;
    @FXML private TableColumn<Prestito, String> titoloPrestitoCol;
    @FXML private TableColumn<Prestito, String> utentePrestitoCol;
    @FXML private TableColumn<Prestito, String> dataInizioCol;
    @FXML private TableColumn<Prestito, String> dataScadenzaCol;
    @FXML private Label totalePrestitiLabel;

    @FXML private TableView<Libro> disponibiliTable;
    @FXML private TableColumn<Libro, String> isbnDispCol;
    @FXML private TableColumn<Libro, String> titoloDispCol;
    @FXML private TableColumn<Libro, String> autoreDispCol;
    @FXML private TableColumn<Libro, Integer> annoDispCol;
    @FXML private TableColumn<Libro, String> genereDispCol;
    @FXML private Label totaleDisponibiliLabel;

    private MainApp mainApp;
    private final ObservableList<Prestito> listaPrestitiReport = FXCollections.observableArrayList();
    private final ObservableList<Libro> listaDisponibiliReport = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        isbnPrestitoCol.setCellValueFactory(cell -> cell.getValue().isbnLibroProperty());
        titoloPrestitoCol.setCellValueFactory(cell -> cell.getValue().titoloLibroProperty());
        utentePrestitoCol.setCellValueFactory(cell -> cell.getValue().nomeUtenteProperty());
        dataInizioCol.setCellValueFactory(cell ->
            new SimpleStringProperty(DateUtil.format(cell.getValue().getDataInizio())));
        dataScadenzaCol.setCellValueFactory(cell ->
            new SimpleStringProperty(DateUtil.format(cell.getValue().getDataRestituzionePrevista())));

        isbnDispCol.setCellValueFactory(cell -> cell.getValue().isbnProperty());
        titoloDispCol.setCellValueFactory(cell -> cell.getValue().titoloProperty());
        autoreDispCol.setCellValueFactory(cell -> cell.getValue().autoreProperty());
        annoDispCol.setCellValueFactory(cell -> cell.getValue().annoPubblicazioneProperty().asObject());
        genereDispCol.setCellValueFactory(cell -> cell.getValue().genereProperty());
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        aggiornaDati();
    }

    @FXML
    public void aggiornaDati() {
        if (mainApp == null) return;

        // Report 1: Libri attualmente in prestito, ordinati di default per scadenza più vicina
        listaPrestitiReport.setAll(mainApp.getPrestitiData());
        listaPrestitiReport.sort(Comparator.comparing(Prestito::getDataRestituzionePrevista));
        prestitiTable.setItems(listaPrestitiReport);
        totalePrestitiLabel.setText("Totale in prestito: " + listaPrestitiReport.size());

        // Report 2: Libri attualmente disponibili
        listaDisponibiliReport.setAll(
            mainApp.getLibriData().stream()
                .filter(Libro::isDisponibile)
                .collect(Collectors.toList())
        );
        disponibiliTable.setItems(listaDisponibiliReport);
        totaleDisponibiliLabel.setText("Totale disponibili: " + listaDisponibiliReport.size());
    }

    @FXML
    private void handleOrdinaScadenzaAsc() {
        listaPrestitiReport.sort(Comparator.comparing(Prestito::getDataRestituzionePrevista));
    }

    @FXML
    private void handleOrdinaScadenzaDesc() {
        listaPrestitiReport.sort(Comparator.comparing(Prestito::getDataRestituzionePrevista).reversed());
    }
}