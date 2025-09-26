package it.epicode.dao;

import it.epicode.entity.ElementoCatalogo;
import it.epicode.entity.Prestito;
import it.epicode.entity.Utente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * DAO per la gestione dei prestiti
 */
public class PrestitoDAO {

    private final EntityManager entityManager;

    /**
     * Costruttore
     * @param entityManager entity manager JPA
     */
    public PrestitoDAO(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Salva un nuovo prestito
     * @param prestito prestito da salvare
     */
    public void save(Prestito prestito) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(prestito);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante il salvataggio del prestito: " + e.getMessage(), e);
        }
    }

    /**
     * Trova un prestito per ID
     * @param id ID del prestito
     * @return Optional contenente il prestito se trovato
     */
    public Optional<Prestito> findById(Long id) {
        try {
            Prestito prestito = entityManager.find(Prestito.class, id);
            return Optional.ofNullable(prestito);
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca per ID: " + e.getMessage(), e);
        }
    }

    /**
     * Trova tutti i prestiti
     * @return lista di tutti i prestiti
     */
    public List<Prestito> findAll() {
        try {
            TypedQuery<Prestito> query = entityManager.createQuery(
                "SELECT p FROM Prestito p", Prestito.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante il recupero di tutti i prestiti: " + e.getMessage(), e);
        }
    }

    /**
     * Trova prestiti attivi per numero tessera utente
     * @param numeroTessera numero tessera dell'utente
     * @return lista dei prestiti attivi dell'utente
     */
    public List<Prestito> findPrestitiAttiviByUtente(String numeroTessera) {
        try {
            TypedQuery<Prestito> query = entityManager.createQuery(
                "SELECT p FROM Prestito p WHERE p.utente.numeroTessera = :numeroTessera AND p.dataRestituzioneEffettiva IS NULL", 
                Prestito.class);
            query.setParameter("numeroTessera", numeroTessera);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca prestiti attivi per utente: " + e.getMessage(), e);
        }
    }

    /**
     * Trova tutti i prestiti (attivi e passati) per numero tessera utente
     * @param numeroTessera numero tessera dell'utente
     * @return lista di tutti i prestiti dell'utente
     */
    public List<Prestito> findAllPrestitiByUtente(String numeroTessera) {
        try {
            TypedQuery<Prestito> query = entityManager.createQuery(
                "SELECT p FROM Prestito p WHERE p.utente.numeroTessera = :numeroTessera ORDER BY p.dataInizioPrestito DESC", 
                Prestito.class);
            query.setParameter("numeroTessera", numeroTessera);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca di tutti i prestiti per utente: " + e.getMessage(), e);
        }
    }

    /**
     * Trova prestiti scaduti e non ancora restituiti
     * @return lista dei prestiti scaduti
     */
    public List<Prestito> findPrestitiScaduti() {
        try {
            TypedQuery<Prestito> query = entityManager.createQuery(
                "SELECT p FROM Prestito p WHERE p.dataRestituzioneEffettiva IS NULL AND p.dataRestituzionePrevista < :oggi", 
                Prestito.class);
            query.setParameter("oggi", LocalDate.now());
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca prestiti scaduti: " + e.getMessage(), e);
        }
    }

    /**
     * Trova prestiti attivi per un elemento specifico
     * @param isbn ISBN dell'elemento
     * @return lista dei prestiti attivi per l'elemento
     */
    public List<Prestito> findPrestitiAttiviByElemento(String isbn) {
        try {
            TypedQuery<Prestito> query = entityManager.createQuery(
                "SELECT p FROM Prestito p WHERE p.elementoPrestato.isbn = :isbn AND p.dataRestituzioneEffettiva IS NULL", 
                Prestito.class);
            query.setParameter("isbn", isbn);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca prestiti attivi per elemento: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica se un elemento è attualmente in prestito
     * @param isbn ISBN dell'elemento
     * @return true se l'elemento è in prestito, false altrimenti
     */
    public boolean isElementoInPrestito(String isbn) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(p) FROM Prestito p WHERE p.elementoPrestato.isbn = :isbn AND p.dataRestituzioneEffettiva IS NULL", 
                Long.class);
            query.setParameter("isbn", isbn);
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la verifica prestito elemento: " + e.getMessage(), e);
        }
    }

    /**
     * Aggiorna un prestito
     * @param prestito prestito da aggiornare
     * @return prestito aggiornato
     */
    public Prestito update(Prestito prestito) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            Prestito updated = entityManager.merge(prestito);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante l'aggiornamento del prestito: " + e.getMessage(), e);
        }
    }

    /**
     * Registra la restituzione di un prestito
     * @param prestitoId ID del prestito
     * @param dataRestituzione data di restituzione effettiva
     * @return true se la restituzione è stata registrata, false se il prestito non è stato trovato
     */
    public boolean registraRestituzione(Long prestitoId, LocalDate dataRestituzione) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            Prestito prestito = entityManager.find(Prestito.class, prestitoId);
            if (prestito != null && prestito.getDataRestituzioneEffettiva() == null) {
                prestito.setDataRestituzioneEffettiva(dataRestituzione);
                entityManager.merge(prestito);
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante la registrazione della restituzione: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina un prestito
     * @param id ID del prestito da eliminare
     * @return true se il prestito è stato eliminato, false se non trovato
     */
    public boolean deleteById(Long id) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            Prestito prestito = entityManager.find(Prestito.class, id);
            if (prestito != null) {
                entityManager.remove(prestito);
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante l'eliminazione del prestito: " + e.getMessage(), e);
        }
    }
}