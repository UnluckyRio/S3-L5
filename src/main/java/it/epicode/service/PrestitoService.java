package it.epicode.service;

import it.epicode.dao.ElementoCatalogoDAO;
import it.epicode.dao.PrestitoDAO;
import it.epicode.dao.UtenteDAO;
import it.epicode.entity.ElementoCatalogo;
import it.epicode.entity.Prestito;
import it.epicode.entity.Utente;
import it.epicode.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servizio per la gestione dei prestiti
 */
public class PrestitoService {

    private final PrestitoDAO prestitoDAO;
    private final UtenteDAO utenteDAO;
    private final ElementoCatalogoDAO elementoCatalogoDAO;
    private final EntityManager entityManager;

    /**
     * Costruttore
     */
    public PrestitoService() {
        this.entityManager = JPAUtil.getEntityManager();
        this.prestitoDAO = new PrestitoDAO(entityManager);
        this.utenteDAO = new UtenteDAO(entityManager);
        this.elementoCatalogoDAO = new ElementoCatalogoDAO(entityManager);
    }

    /**
     * Registra un nuovo prestito
     * @param numeroTessera numero tessera dell'utente
     * @param isbn ISBN dell'elemento da prestare
     * @param dataInizio data di inizio del prestito
     * @return il prestito creato
     * @throws IllegalArgumentException se l'utente o l'elemento non esistono o se l'elemento è già in prestito
     */
    public Prestito registraPrestito(String numeroTessera, String isbn, LocalDate dataInizio) {
        // Validazione parametri
        if (numeroTessera == null || numeroTessera.trim().isEmpty()) {
            throw new IllegalArgumentException("Il numero tessera non può essere vuoto");
        }
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ISBN non può essere vuoto");
        }
        if (dataInizio == null) {
            throw new IllegalArgumentException("La data di inizio non può essere null");
        }

        // Verifica esistenza utente
        Optional<Utente> utenteOpt = utenteDAO.findByNumeroTessera(numeroTessera);
        if (utenteOpt.isEmpty()) {
            throw new IllegalArgumentException("Utente con numero tessera " + numeroTessera + " non trovato");
        }

        // Verifica esistenza elemento
        Optional<ElementoCatalogo> elementoOpt = elementoCatalogoDAO.findByIsbn(isbn);
        if (elementoOpt.isEmpty()) {
            throw new IllegalArgumentException("Elemento con ISBN " + isbn + " non trovato");
        }

        // Verifica che l'elemento non sia già in prestito
        if (prestitoDAO.isElementoInPrestito(isbn)) {
            throw new IllegalArgumentException("L'elemento con ISBN " + isbn + " è già in prestito");
        }

        // Crea il prestito
        Prestito prestito = new Prestito(utenteOpt.get(), elementoOpt.get(), dataInizio);
        prestitoDAO.save(prestito);

        System.out.println("Prestito registrato con successo per l'utente " + numeroTessera + 
                          " - Elemento: " + elementoOpt.get().getTitolo());
        return prestito;
    }

    /**
     * Registra la restituzione di un prestito
     * @param prestitoId ID del prestito
     * @param dataRestituzione data di restituzione effettiva
     * @return true se la restituzione è stata registrata, false altrimenti
     */
    public boolean registraRestituzione(Long prestitoId, LocalDate dataRestituzione) {
        if (prestitoId == null) {
            throw new IllegalArgumentException("L'ID del prestito non può essere null");
        }
        if (dataRestituzione == null) {
            throw new IllegalArgumentException("La data di restituzione non può essere null");
        }

        boolean success = prestitoDAO.registraRestituzione(prestitoId, dataRestituzione);
        if (success) {
            System.out.println("Restituzione registrata con successo per il prestito ID: " + prestitoId);
        } else {
            System.out.println("Prestito non trovato o già restituito: " + prestitoId);
        }
        return success;
    }

    /**
     * Trova elementi in prestito per numero tessera utente
     * @param numeroTessera numero tessera dell'utente
     * @return lista dei prestiti attivi dell'utente
     */
    public List<Prestito> trovaElementiInPrestitoPerUtente(String numeroTessera) {
        if (numeroTessera == null || numeroTessera.trim().isEmpty()) {
            throw new IllegalArgumentException("Il numero tessera non può essere vuoto");
        }

        return prestitoDAO.findPrestitiAttiviByUtente(numeroTessera);
    }

    /**
     * Trova tutti i prestiti (attivi e passati) per numero tessera utente
     * @param numeroTessera numero tessera dell'utente
     * @return lista di tutti i prestiti dell'utente
     */
    public List<Prestito> trovaTuttiPrestitiPerUtente(String numeroTessera) {
        if (numeroTessera == null || numeroTessera.trim().isEmpty()) {
            throw new IllegalArgumentException("Il numero tessera non può essere vuoto");
        }

        return prestitoDAO.findAllPrestitiByUtente(numeroTessera);
    }

    /**
     * Trova prestiti scaduti e non ancora restituiti
     * @return lista dei prestiti scaduti
     */
    public List<Prestito> trovaPrestitiScaduti() {
        return prestitoDAO.findPrestitiScaduti();
    }

    /**
     * Verifica se un elemento è attualmente in prestito
     * @param isbn ISBN dell'elemento
     * @return true se l'elemento è in prestito, false altrimenti
     */
    public boolean isElementoInPrestito(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return false;
        }

        return prestitoDAO.isElementoInPrestito(isbn);
    }

    /**
     * Trova prestiti attivi per un elemento specifico
     * @param isbn ISBN dell'elemento
     * @return lista dei prestiti attivi per l'elemento
     */
    public List<Prestito> trovaPrestitiAttiviPerElemento(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ISBN non può essere vuoto");
        }

        return prestitoDAO.findPrestitiAttiviByElemento(isbn);
    }

    /**
     * Ottiene tutti i prestiti
     * @return lista di tutti i prestiti
     */
    public List<Prestito> ottieniTuttiIPrestiti() {
        return prestitoDAO.findAll();
    }

    /**
     * Trova un prestito per ID
     * @param id ID del prestito
     * @return Optional contenente il prestito se trovato
     */
    public Optional<Prestito> trovaPrestito(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'ID non può essere null");
        }

        return prestitoDAO.findById(id);
    }

    /**
     * Calcola i giorni di ritardo per un prestito scaduto
     * @param prestito prestito da verificare
     * @return numero di giorni di ritardo, 0 se non è in ritardo
     */
    public long calcolaGiorniRitardo(Prestito prestito) {
        if (prestito == null) {
            return 0;
        }

        LocalDate dataRiferimento = prestito.getDataRestituzioneEffettiva() != null 
            ? prestito.getDataRestituzioneEffettiva() 
            : LocalDate.now();

        if (dataRiferimento.isAfter(prestito.getDataRestituzionePrevista())) {
            return dataRiferimento.toEpochDay() - prestito.getDataRestituzionePrevista().toEpochDay();
        }

        return 0;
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