package com.biblioteca.model;

import javafx.beans.property.*;

public class Libro {
    private final StringProperty isbn;
    private final StringProperty titolo;
    private final StringProperty autore;
    private final IntegerProperty annoPubblicazione;
    private final StringProperty genere;
    private final BooleanProperty disponibile;

    // Costruttore vuoto richiesto da Jackson per leggere il JSON
    public Libro() {
        this("", "", "", 2024, "");
    }

    public Libro(String isbn, String titolo, String autore, int annoPubblicazione, String genere) {
        this.isbn = new SimpleStringProperty(isbn);
        this.titolo = new SimpleStringProperty(titolo);
        this.autore = new SimpleStringProperty(autore);
        this.annoPubblicazione = new SimpleIntegerProperty(annoPubblicazione);
        this.genere = new SimpleStringProperty(genere);
        this.disponibile = new SimpleBooleanProperty(true);
    }

    public String getIsbn() { return isbn.get(); }
    public void setIsbn(String isbn) { this.isbn.set(isbn); }
    public StringProperty isbnProperty() { return isbn; }

    public String getTitolo() { return titolo.get(); }
    public void setTitolo(String titolo) { this.titolo.set(titolo); }
    public StringProperty titoloProperty() { return titolo; }

    public String getAutore() { return autore.get(); }
    public void setAutore(String autore) { this.autore.set(autore); }
    public StringProperty autoreProperty() { return autore; }

    public int getAnnoPubblicazione() { return annoPubblicazione.get(); }
    public void setAnnoPubblicazione(int anno) { this.annoPubblicazione.set(anno); }
    public IntegerProperty annoPubblicazioneProperty() { return annoPubblicazione; }

    public String getGenere() { return genere.get(); }
    public void setGenere(String genere) { this.genere.set(genere); }
    public StringProperty genereProperty() { return genere; }

    public boolean isDisponibile() { return disponibile.get(); }
    public void setDisponibile(boolean disponibile) { this.disponibile.set(disponibile); }
    public BooleanProperty disponibileProperty() { return disponibile; }
}