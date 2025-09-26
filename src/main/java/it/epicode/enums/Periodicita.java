package it.epicode.enums;

/**
 * Enum che definisce la periodicità delle riviste
 */
public enum Periodicita {
    SETTIMANALE("Settimanale"),
    MENSILE("Mensile"),
    SEMESTRALE("Semestrale");

    private final String descrizione;

    /**
     * Costruttore dell'enum
     * @param descrizione descrizione della periodicità
     */
    Periodicita(String descrizione) {
        this.descrizione = descrizione;
    }

    /**
     * Getter per la descrizione
     * @return descrizione della periodicità
     */
    public String getDescrizione() {
        return descrizione;
    }

    @Override
    public String toString() {
        return descrizione;
    }
}