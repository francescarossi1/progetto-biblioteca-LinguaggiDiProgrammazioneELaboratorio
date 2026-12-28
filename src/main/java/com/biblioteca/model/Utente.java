package com.biblioteca.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Utente {
    private final StringProperty idUtente;
    private final StringProperty nome;
    private final StringProperty cognome;
    private final StringProperty email;
    private final StringProperty telefono;

    // Costruttore vuoto richiesto da Jackson
    public Utente() {
        this("", "", "", "", "");
    }

    public Utente(String idUtente, String nome, String cognome, String email, String telefono) {
        this.idUtente = new SimpleStringProperty(idUtente);
        this.nome = new SimpleStringProperty(nome);
        this.cognome = new SimpleStringProperty(cognome);
        this.email = new SimpleStringProperty(email);
        this.telefono = new SimpleStringProperty(telefono);
    }

    public String getIdUtente() { return idUtente.get(); }
    public void setIdUtente(String idUtente) { this.idUtente.set(idUtente); }
    public StringProperty idUtenteProperty() { return idUtente; }

    public String getNome() { return nome.get(); }
    public void setNome(String nome) { this.nome.set(nome); }
    public StringProperty nomeProperty() { return nome; }

    public String getCognome() { return cognome.get(); }
    public void setCognome(String cognome) { this.cognome.set(cognome); }
    public StringProperty cognomeProperty() { return cognome; }

    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }
    public StringProperty emailProperty() { return email; }

    public String getTelefono() { return telefono.get(); }
    public void setTelefono(String telefono) { this.telefono.set(telefono); }
    public StringProperty telefonoProperty() { return telefono; }
}