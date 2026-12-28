package com.biblioteca.model;

import java.util.ArrayList;
import java.util.List;

public class BibliotecaWrapper {
    private List<Libro> libri = new ArrayList<>();
    private List<Utente> utenti = new ArrayList<>();
    private List<Prestito> prestiti = new ArrayList<>();

    public List<Libro> getLibri() { return libri; }
    public void setLibri(List<Libro> libri) { this.libri = libri; }

    public List<Utente> getUtenti() { return utenti; }
    public void setUtenti(List<Utente> utenti) { this.utenti = utenti; }

    public List<Prestito> getPrestiti() { return prestiti; }
    public void setPrestiti(List<Prestito> prestiti) { this.prestiti = prestiti; }
}