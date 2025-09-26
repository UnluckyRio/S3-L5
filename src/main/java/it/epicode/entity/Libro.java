package it.epicode.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Entità che rappresenta un libro nel catalogo bibliotecario
 */
@Entity
@Table(name = "libri")
@DiscriminatorValue("LIBRO")
public class Libro extends ElementoCatalogo {

    @Column(name = "autore", nullable = false, length = 255)
    @NotBlank(message = "L'autore è obbligatorio")
    private String autore;

    @Column(name = "genere", nullable = false, length = 100)
    @NotBlank(message = "Il genere è obbligatorio")
    private String genere;

    /**
     * Costruttore di default
     */
    public Libro() {
        super();
    }

    /**
     * Costruttore con parametri
     * @param isbn codice ISBN
     * @param titolo titolo del libro
     * @param annoPubblicazione anno di pubblicazione
     * @param numeroPagine numero di pagine
     * @param autore autore del libro
     * @param genere genere del libro
     */
    public Libro(String isbn, String titolo, Integer annoPubblicazione, Integer numeroPagine, 
                 String autore, String genere) {
        super(isbn, titolo, annoPubblicazione, numeroPagine);
        this.autore = autore;
        this.genere = genere;
    }

    // Getters e Setters
    public String getAutore() {
        return autore;
    }

    public void setAutore(String autore) {
        this.autore = autore;
    }

    public String getGenere() {
        return genere;
    }

    public void setGenere(String genere) {
        this.genere = genere;
    }

    @Override
    public String toString() {
        return "Libro{" +
                "isbn='" + getIsbn() + '\'' +
                ", titolo='" + getTitolo() + '\'' +
                ", annoPubblicazione=" + getAnnoPubblicazione() +
                ", numeroPagine=" + getNumeroPagine() +
                ", autore='" + autore + '\'' +
                ", genere='" + genere + '\'' +
                '}';
    }
}