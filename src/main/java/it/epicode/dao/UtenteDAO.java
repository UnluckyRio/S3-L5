package it.epicode.dao;

import it.epicode.entity.Utente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * DAO per la gestione degli utenti
 */
public class UtenteDAO {

    private final EntityManager entityManager;

    /**
     * Costruttore
     * @param entityManager entity manager JPA
     */
    public UtenteDAO(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Salva un nuovo utente
     * @param utente utente da salvare
     */
    public void save(Utente utente) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(utente);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante il salvataggio dell'utente: " + e.getMessage(), e);
        }
    }

    /**
     * Trova un utente per numero tessera
     * @param numeroTessera numero tessera dell'utente
     * @return Optional contenente l'utente se trovato
     */
    public Optional<Utente> findByNumeroTessera(String numeroTessera) {
        try {
            Utente utente = entityManager.find(Utente.class, numeroTessera);
            return Optional.ofNullable(utente);
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca per numero tessera: " + e.getMessage(), e);
        }
    }

    /**
     * Trova tutti gli utenti
     * @return lista di tutti gli utenti
     */
    public List<Utente> findAll() {
        try {
            TypedQuery<Utente> query = entityManager.createQuery(
                "SELECT u FROM Utente u", Utente.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante il recupero di tutti gli utenti: " + e.getMessage(), e);
        }
    }

    /**
     * Trova utenti per nome e cognome
     * @param nome nome dell'utente
     * @param cognome cognome dell'utente
     * @return lista degli utenti con nome e cognome specificati
     */
    public List<Utente> findByNomeAndCognome(String nome, String cognome) {
        try {
            TypedQuery<Utente> query = entityManager.createQuery(
                "SELECT u FROM Utente u WHERE LOWER(u.nome) LIKE LOWER(:nome) AND LOWER(u.cognome) LIKE LOWER(:cognome)", 
                Utente.class);
            query.setParameter("nome", "%" + nome + "%");
            query.setParameter("cognome", "%" + cognome + "%");
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca per nome e cognome: " + e.getMessage(), e);
        }
    }

    /**
     * Aggiorna un utente
     * @param utente utente da aggiornare
     * @return utente aggiornato
     */
    public Utente update(Utente utente) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            Utente updated = entityManager.merge(utente);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante l'aggiornamento dell'utente: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina un utente per numero tessera
     * @param numeroTessera numero tessera dell'utente da eliminare
     * @return true se l'utente è stato eliminato, false se non trovato
     */
    public boolean deleteByNumeroTessera(String numeroTessera) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            Utente utente = entityManager.find(Utente.class, numeroTessera);
            if (utente != null) {
                entityManager.remove(utente);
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
            throw new RuntimeException("Errore durante l'eliminazione dell'utente: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica se un utente esiste per numero tessera
     * @param numeroTessera numero tessera da verificare
     * @return true se l'utente esiste, false altrimenti
     */
    public boolean existsByNumeroTessera(String numeroTessera) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(u) FROM Utente u WHERE u.numeroTessera = :numeroTessera", Long.class);
            query.setParameter("numeroTessera", numeroTessera);
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la verifica esistenza numero tessera: " + e.getMessage(), e);
        }
    }
}