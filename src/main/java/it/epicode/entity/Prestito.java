package it.epicode.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Entità che rappresenta un prestito di un elemento del catalogo
 */
@Entity
@Table(name = "prestiti")
public class Prestito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // Relazione molti-a-uno con Utente
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "numero_tessera_utente", nullable = false)
    @NotNull(message = "L'utente è obbligatorio")
    private Utente utente;

    // Relazione molti-a-uno con ElementoCatalogo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "isbn_elemento", nullable = false)
    @NotNull(message = "L'elemento prestato è obbligatorio")
    private ElementoCatalogo elementoPrestato;

    @Column(name = "data_inizio_prestito", nullable = false)
    @NotNull(message = "La data di inizio prestito è obbligatoria")
    private LocalDate dataInizioPrestito;

    @Column(name = "data_restituzione_prevista", nullable = false)
    private LocalDate dataRestituzionePrevista;

    @Column(name = "data_restituzione_effettiva")
    private LocalDate dataRestituzioneEffettiva;

    /**
     * Costruttore di default
     */
    public Prestito() {}

    /**
     * Costruttore con parametri
     * @param utente utente che effettua il prestito
     * @param elementoPrestato elemento prestato
     * @param dataInizioPrestito data di inizio del prestito
     */
    public Prestito(Utente utente, ElementoCatalogo elementoPrestato, LocalDate dataInizioPrestito) {
        this.utente = utente;
        this.elementoPrestato = elementoPrestato;
        this.dataInizioPrestito = dataInizioPrestito;
        // Calcolo automatico della data di restituzione prevista (30 giorni dopo l'inizio)
        this.dataRestituzionePrevista = dataInizioPrestito.plusDays(30);
    }

    /**
     * Metodo per registrare la restituzione dell'elemento
     * @param dataRestituzione data di restituzione effettiva
     */
    public void registraRestituzione(LocalDate dataRestituzione) {
        this.dataRestituzioneEffettiva = dataRestituzione;
    }

    /**
     * Verifica se il prestito è scaduto e non ancora restituito
     * @return true se il prestito è scaduto, false altrimenti
     */
    public boolean isScaduto() {
        return dataRestituzioneEffettiva == null && 
               LocalDate.now().isAfter(dataRestituzionePrevista);
    }

    /**
     * Verifica se il prestito è ancora attivo (non restituito)
     * @return true se il prestito è attivo, false altrimenti
     */
    public boolean isAttivo() {
        return dataRestituzioneEffettiva == null;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utente getUtente() {
        return utente;
    }

    public void setUtente(Utente utente) {
        this.utente = utente;
    }

    public ElementoCatalogo getElementoPrestato() {
        return elementoPrestato;
    }

    public void setElementoPrestato(ElementoCatalogo elementoPrestato) {
        this.elementoPrestato = elementoPrestato;
    }

    public LocalDate getDataInizioPrestito() {
        return dataInizioPrestito;
    }

    public void setDataInizioPrestito(LocalDate dataInizioPrestito) {
        this.dataInizioPrestito = dataInizioPrestito;
        // Ricalcola la data di restituzione prevista quando cambia la data di inizio
        if (dataInizioPrestito != null) {
            this.dataRestituzionePrevista = dataInizioPrestito.plusDays(30);
        }
    }

    public LocalDate getDataRestituzionePrevista() {
        return dataRestituzionePrevista;
    }

    public void setDataRestituzionePrevista(LocalDate dataRestituzionePrevista) {
        this.dataRestituzionePrevista = dataRestituzionePrevista;
    }

    public LocalDate getDataRestituzioneEffettiva() {
        return dataRestituzioneEffettiva;
    }

    public void setDataRestituzioneEffettiva(LocalDate dataRestituzioneEffettiva) {
        this.dataRestituzioneEffettiva = dataRestituzioneEffettiva;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Prestito)) return false;
        Prestito prestito = (Prestito) o;
        return id != null ? id.equals(prestito.id) : prestito.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Prestito{" +
                "id=" + id +
                ", utente=" + (utente != null ? utente.getNumeroTessera() : "null") +
                ", elementoPrestato=" + (elementoPrestato != null ? elementoPrestato.getIsbn() : "null") +
                ", dataInizioPrestito=" + dataInizioPrestito +
                ", dataRestituzionePrevista=" + dataRestituzionePrevista +
                ", dataRestituzioneEffettiva=" + dataRestituzioneEffettiva +
                '}';
    }
}