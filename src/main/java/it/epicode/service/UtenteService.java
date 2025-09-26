package it.epicode.service;

import it.epicode.dao.UtenteDAO;
import it.epicode.entity.Utente;
import it.epicode.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servizio per la gestione degli utenti
 */
public class UtenteService {

    private final UtenteDAO utenteDAO;
    private final EntityManager entityManager;

    /**
     * Costruttore
     */
    public UtenteService() {
        this.entityManager = JPAUtil.getEntityManager();
        this.utenteDAO = new UtenteDAO(entityManager);
    }

    /**
     * Registra un nuovo utente
     * @param numeroTessera numero tessera dell'utente
     * @param nome nome dell'utente
     * @param cognome cognome dell'utente
     * @param dataNascita data di nascita dell'utente
     * @return l'utente creato
     * @throws IllegalArgumentException se il numero tessera esiste già o i dati non sono validi
     */
    public Utente registraUtente(String numeroTessera, String nome, String cognome, LocalDate dataNascita) {
        // Validazione parametri
        if (numeroTessera == null || numeroTessera.trim().isEmpty()) {
            throw new IllegalArgumentException("Il numero tessera non può essere vuoto");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome non può essere vuoto");
        }
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il cognome non può essere vuoto");
        }
        if (dataNascita == null) {
            throw new IllegalArgumentException("La data di nascita non può essere null");
        }
        if (dataNascita.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La data di nascita deve essere nel passato");
        }

        // Verifica che il numero tessera non esista già
        if (utenteDAO.existsByNumeroTessera(numeroTessera)) {
            throw new IllegalArgumentException("Esiste già un utente con numero tessera: " + numeroTessera);
        }

        // Crea e salva l'utente
        Utente utente = new Utente(numeroTessera, nome, cognome, dataNascita);
        utenteDAO.save(utente);

        System.out.println("Utente registrato con successo: " + nome + " " + cognome + 
                          " (Tessera: " + numeroTessera + ")");
        return utente;
    }

    /**
     * Cerca un utente per numero tessera
     * @param numeroTessera numero tessera dell'utente
     * @return Optional contenente l'utente se trovato
     */
    public Optional<Utente> cercaUtente(String numeroTessera) {
        if (numeroTessera == null || numeroTessera.trim().isEmpty()) {
            throw new IllegalArgumentException("Il numero tessera non può essere vuoto");
        }

        return utenteDAO.findByNumeroTessera(numeroTessera);
    }

    /**
     * Cerca utenti per nome e cognome
     * @param nome nome dell'utente
     * @param cognome cognome dell'utente
     * @return lista degli utenti trovati
     */
    public List<Utente> cercaUtentiPerNomeECognome(String nome, String cognome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome non può essere vuoto");
        }
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il cognome non può essere vuoto");
        }

        return utenteDAO.findByNomeAndCognome(nome, cognome);
    }

    /**
     * Ottiene tutti gli utenti
     * @return lista di tutti gli utenti
     */
    public List<Utente> ottieniTuttiGliUtenti() {
        return utenteDAO.findAll();
    }

    /**
     * Aggiorna i dati di un utente
     * @param utente utente da aggiornare
     * @return utente aggiornato
     * @throws IllegalArgumentException se l'utente non esiste
     */
    public Utente aggiornaUtente(Utente utente) {
        if (utente == null) {
            throw new IllegalArgumentException("L'utente non può essere null");
        }

        if (!utenteDAO.existsByNumeroTessera(utente.getNumeroTessera())) {
            throw new IllegalArgumentException("Utente con numero tessera " + 
                                             utente.getNumeroTessera() + " non trovato");
        }

        Utente updated = utenteDAO.update(utente);
        System.out.println("Utente aggiornato con successo: " + updated.getNome() + " " + updated.getCognome());
        return updated;
    }

    /**
     * Elimina un utente per numero tessera
     * @param numeroTessera numero tessera dell'utente da eliminare
     * @return true se l'utente è stato eliminato, false se non trovato
     */
    public boolean eliminaUtente(String numeroTessera) {
        if (numeroTessera == null || numeroTessera.trim().isEmpty()) {
            throw new IllegalArgumentException("Il numero tessera non può essere vuoto");
        }

        boolean eliminato = utenteDAO.deleteByNumeroTessera(numeroTessera);
        if (eliminato) {
            System.out.println("Utente con numero tessera " + numeroTessera + " eliminato con successo");
        } else {
            System.out.println("Nessun utente trovato con numero tessera: " + numeroTessera);
        }
        return eliminato;
    }

    /**
     * Verifica se un utente esiste per numero tessera
     * @param numeroTessera numero tessera da verificare
     * @return true se l'utente esiste, false altrimenti
     */
    public boolean esisteUtente(String numeroTessera) {
        if (numeroTessera == null || numeroTessera.trim().isEmpty()) {
            return false;
        }

        return utenteDAO.existsByNumeroTessera(numeroTessera);
    }

    /**
     * Calcola l'età di un utente
     * @param utente utente di cui calcolare l'età
     * @return età dell'utente in anni
     */
    public int calcolaEta(Utente utente) {
        if (utente == null || utente.getDataNascita() == null) {
            return 0;
        }

        return LocalDate.now().getYear() - utente.getDataNascita().getYear();
    }

    /**
     * Chiude le risorse del servizio
     */
    public void close() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
    }
}