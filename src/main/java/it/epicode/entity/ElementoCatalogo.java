package it.epicode.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Classe base astratta per gli elementi del catalogo bibliotecario
 */
@Entity
@Table(name = "elementi_catalogo")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_elemento", discriminatorType = DiscriminatorType.STRING)
public abstract class ElementoCatalogo {

    @Id
    @Column(name = "isbn", length = 20)
    @NotBlank(message = "Il codice ISBN è obbligatorio")
    private String isbn;

    @Column(name = "titolo", nullable = false, length = 255)
    @NotBlank(message = "Il titolo è obbligatorio")
    private String titolo;

    @Column(name = "anno_pubblicazione", nullable = false)
    @NotNull(message = "L'anno di pubblicazione è obbligatorio")
    @Min(value = 1000, message = "L'anno di pubblicazione deve essere valido")
    private Integer annoPubblicazione;

    @Column(name = "numero_pagine", nullable = false)
    @NotNull(message = "Il numero di pagine è obbligatorio")
    @Min(value = 1, message = "Il numero di pagine deve essere maggiore di 0")
    private Integer numeroPagine;

    /**
     * Costruttore di default
     */
    public ElementoCatalogo() {}

    /**
     * Costruttore con parametri
     * @param isbn codice ISBN
     * @param titolo titolo dell'elemento
     * @param annoPubblicazione anno di pubblicazione
     * @param numeroPagine numero di pagine
     */
    public ElementoCatalogo(String isbn, String titolo, Integer annoPubblicazione, Integer numeroPagine) {
        this.isbn = isbn;
        this.titolo = titolo;
        this.annoPubblicazione = annoPubblicazione;
        this.numeroPagine = numeroPagine;
    }

    // Getters e Setters
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    public Integer getAnnoPubblicazione() {
        return annoPubblicazione;
    }

    public void setAnnoPubblicazione(Integer annoPubblicazione) {
        this.annoPubblicazione = annoPubblicazione;
    }

    public Integer getNumeroPagine() {
        return numeroPagine;
    }

    public void setNumeroPagine(Integer numeroPagine) {
        this.numeroPagine = numeroPagine;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ElementoCatalogo)) return false;
        ElementoCatalogo that = (ElementoCatalogo) o;
        return isbn != null ? isbn.equals(that.isbn) : that.isbn == null;
    }

    @Override
    public int hashCode() {
        return isbn != null ? isbn.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "ElementoCatalogo{" +
                "isbn='" + isbn + '\'' +
                ", titolo='" + titolo + '\'' +
                ", annoPubblicazione=" + annoPubblicazione +
                ", numeroPagine=" + numeroPagine +
                '}';
    }
}