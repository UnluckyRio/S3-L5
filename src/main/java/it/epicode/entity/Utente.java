package it.epicode.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entità che rappresenta un utente della biblioteca
 */
@Entity
@Table(name = "utenti")
public class Utente {

    @Id
    @Column(name = "numero_tessera", length = 20)
    @NotBlank(message = "Il numero tessera è obbligatorio")
    private String numeroTessera;

    @Column(name = "nome", nullable = false, length = 100)
    @NotBlank(message = "Il nome è obbligatorio")
    private String nome;

    @Column(name = "cognome", nullable = false, length = 100)
    @NotBlank(message = "Il cognome è obbligatorio")
    private String cognome;

    @Column(name = "data_nascita", nullable = false)
    @NotNull(message = "La data di nascita è obbligatoria")
    @Past(message = "La data di nascita deve essere nel passato")
    private LocalDate dataNascita;

    // Relazione uno-a-molti con Prestito
    @OneToMany(mappedBy = "utente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Prestito> prestiti = new ArrayList<>();

    /**
     * Costruttore di default
     */
    public Utente() {}

    /**
     * Costruttore con parametri
     * @param numeroTessera numero tessera dell'utente
     * @param nome nome dell'utente
     * @param cognome cognome dell'utente
     * @param dataNascita data di nascita dell'utente
     */
    public Utente(String numeroTessera, String nome, String cognome, LocalDate dataNascita) {
        this.numeroTessera = numeroTessera;
        this.nome = nome;
        this.cognome = cognome;
        this.dataNascita = dataNascita;
    }

    // Getters e Setters
    public String getNumeroTessera() {
        return numeroTessera;
    }

    public void setNumeroTessera(String numeroTessera) {
        this.numeroTessera = numeroTessera;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public void setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    public List<Prestito> getPrestiti() {
        return prestiti;
    }

    public void setPrestiti(List<Prestito> prestiti) {
        this.prestiti = prestiti;
    }

    /**
     * Metodo di utilità per aggiungere un prestito
     * @param prestito prestito da aggiungere
     */
    public void addPrestito(Prestito prestito) {
        prestiti.add(prestito);
        prestito.setUtente(this);
    }

    /**
     * Metodo di utilità per rimuovere un prestito
     * @param prestito prestito da rimuovere
     */
    public void removePrestito(Prestito prestito) {
        prestiti.remove(prestito);
        prestito.setUtente(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utente)) return false;
        Utente utente = (Utente) o;
        return numeroTessera != null ? numeroTessera.equals(utente.numeroTessera) : utente.numeroTessera == null;
    }

    @Override
    public int hashCode() {
        return numeroTessera != null ? numeroTessera.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Utente{" +
                "numeroTessera='" + numeroTessera + '\'' +
                ", nome='" + nome + '\'' +
                ", cognome='" + cognome + '\'' +
                ", dataNascita=" + dataNascita +
                '}';
    }
}