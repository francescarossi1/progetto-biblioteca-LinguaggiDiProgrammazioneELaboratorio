package com.biblioteca.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class Prestito {
    private final StringProperty isbnLibro;
    private final StringProperty titoloLibro;
    private final StringProperty nomeUtente;
    private final ObjectProperty<LocalDate> dataInizio;
    private final ObjectProperty<LocalDate> dataRestituzionePrevista;

    public Prestito() {
        this("", "", "", LocalDate.now(), LocalDate.now().plusDays(14));
    }

    public Prestito(String isbnLibro, String titoloLibro, String nomeUtente,
                    LocalDate dataInizio, LocalDate dataRestituzionePrevista) {
        this.isbnLibro = new SimpleStringProperty(isbnLibro);
        this.titoloLibro = new SimpleStringProperty(titoloLibro);
        this.nomeUtente = new SimpleStringProperty(nomeUtente);
        this.dataInizio = new SimpleObjectProperty<>(dataInizio);
        this.dataRestituzionePrevista = new SimpleObjectProperty<>(dataRestituzionePrevista);
    }

    public String getIsbnLibro() { return isbnLibro.get(); }
    public void setIsbnLibro(String isbnLibro) { this.isbnLibro.set(isbnLibro); }
    public StringProperty isbnLibroProperty() { return isbnLibro; }

    public String getTitoloLibro() { return titoloLibro.get(); }
    public void setTitoloLibro(String titoloLibro) { this.titoloLibro.set(titoloLibro); }
    public StringProperty titoloLibroProperty() { return titoloLibro; }

    public String getNomeUtente() { return nomeUtente.get(); }
    public void setNomeUtente(String nomeUtente) { this.nomeUtente.set(nomeUtente); }
    public StringProperty nomeUtenteProperty() { return nomeUtente; }

    public LocalDate getDataInizio() { return dataInizio.get(); }
    public void setDataInizio(LocalDate dataInizio) { this.dataInizio.set(dataInizio); }
    public ObjectProperty<LocalDate> dataInizioProperty() { return dataInizio; }

    public LocalDate getDataRestituzionePrevista() { return dataRestituzionePrevista.get(); }
    public void setDataRestituzionePrevista(LocalDate data) { this.dataRestituzionePrevista.set(data); }
    public ObjectProperty<LocalDate> dataRestituzionePrevistaProperty() { return dataRestituzionePrevista; }
}