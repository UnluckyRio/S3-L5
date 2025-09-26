package it.epicode.entity;

import it.epicode.enums.Periodicita;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

/**
 * Entità che rappresenta una rivista nel catalogo bibliotecario
 */
@Entity
@Table(name = "riviste")
@DiscriminatorValue("RIVISTA")
public class Rivista extends ElementoCatalogo {

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicita", nullable = false)
    @NotNull(message = "La periodicità è obbligatoria")
    private Periodicita periodicita;

    /**
     * Costruttore di default
     */
    public Rivista() {
        super();
    }

    /**
     * Costruttore con parametri
     * @param isbn codice ISBN
     * @param titolo titolo della rivista
     * @param annoPubblicazione anno di pubblicazione
     * @param numeroPagine numero di pagine
     * @param periodicita periodicità della rivista
     */
    public Rivista(String isbn, String titolo, Integer annoPubblicazione, Integer numeroPagine, 
                   Periodicita periodicita) {
        super(isbn, titolo, annoPubblicazione, numeroPagine);
        this.periodicita = periodicita;
    }

    // Getters e Setters
    public Periodicita getPeriodicita() {
        return periodicita;
    }

    public void setPeriodicita(Periodicita periodicita) {
        this.periodicita = periodicita;
    }

    @Override
    public String toString() {
        return "Rivista{" +
                "isbn='" + getIsbn() + '\'' +
                ", titolo='" + getTitolo() + '\'' +
                ", annoPubblicazione=" + getAnnoPubblicazione() +
                ", numeroPagine=" + getNumeroPagine() +
                ", periodicita=" + periodicita +
                '}';
    }
}