package it.epicode.dao;

import it.epicode.entity.ElementoCatalogo;
import it.epicode.entity.Libro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * DAO per la gestione degli elementi del catalogo
 */
public class ElementoCatalogoDAO {

    private final EntityManager entityManager;

    /**
     * Costruttore
     * @param entityManager entity manager JPA
     */
    public ElementoCatalogoDAO(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Salva un nuovo elemento nel catalogo
     * @param elemento elemento da salvare
     */
    public void save(ElementoCatalogo elemento) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(elemento);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante il salvataggio dell'elemento: " + e.getMessage(), e);
        }
    }

    /**
     * Trova un elemento per ISBN
     * @param isbn codice ISBN dell'elemento
     * @return Optional contenente l'elemento se trovato
     */
    public Optional<ElementoCatalogo> findByIsbn(String isbn) {
        try {
            ElementoCatalogo elemento = entityManager.find(ElementoCatalogo.class, isbn);
            return Optional.ofNullable(elemento);
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca per ISBN: " + e.getMessage(), e);
        }
    }

    /**
     * Trova tutti gli elementi del catalogo
     * @return lista di tutti gli elementi
     */
    public List<ElementoCatalogo> findAll() {
        try {
            TypedQuery<ElementoCatalogo> query = entityManager.createQuery(
                "SELECT e FROM ElementoCatalogo e", ElementoCatalogo.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante il recupero di tutti gli elementi: " + e.getMessage(), e);
        }
    }

    /**
     * Trova elementi per anno di pubblicazione
     * @param anno anno di pubblicazione
     * @return lista degli elementi pubblicati nell'anno specificato
     */
    public List<ElementoCatalogo> findByAnnoPubblicazione(Integer anno) {
        try {
            TypedQuery<ElementoCatalogo> query = entityManager.createQuery(
                "SELECT e FROM ElementoCatalogo e WHERE e.annoPubblicazione = :anno", 
                ElementoCatalogo.class);
            query.setParameter("anno", anno);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca per anno: " + e.getMessage(), e);
        }
    }

    /**
     * Trova elementi per titolo (ricerca parziale)
     * @param titolo titolo o parte del titolo da cercare
     * @return lista degli elementi che contengono il titolo specificato
     */
    public List<ElementoCatalogo> findByTitolo(String titolo) {
        try {
            TypedQuery<ElementoCatalogo> query = entityManager.createQuery(
                "SELECT e FROM ElementoCatalogo e WHERE LOWER(e.titolo) LIKE LOWER(:titolo)", 
                ElementoCatalogo.class);
            query.setParameter("titolo", "%" + titolo + "%");
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca per titolo: " + e.getMessage(), e);
        }
    }

    /**
     * Trova libri per autore
     * @param autore nome dell'autore
     * @return lista dei libri dell'autore specificato
     */
    public List<Libro> findLibriByAutore(String autore) {
        try {
            TypedQuery<Libro> query = entityManager.createQuery(
                "SELECT l FROM Libro l WHERE LOWER(l.autore) LIKE LOWER(:autore)", 
                Libro.class);
            query.setParameter("autore", "%" + autore + "%");
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la ricerca per autore: " + e.getMessage(), e);
        }
    }

    /**
     * Aggiorna un elemento del catalogo
     * @param elemento elemento da aggiornare
     * @return elemento aggiornato
     */
    public ElementoCatalogo update(ElementoCatalogo elemento) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            ElementoCatalogo updated = entityManager.merge(elemento);
            transaction.commit();
            return updated;
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Errore durante l'aggiornamento dell'elemento: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina un elemento per ISBN
     * @param isbn codice ISBN dell'elemento da eliminare
     * @return true se l'elemento è stato eliminato, false se non trovato
     */
    public boolean deleteByIsbn(String isbn) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            ElementoCatalogo elemento = entityManager.find(ElementoCatalogo.class, isbn);
            if (elemento != null) {
                entityManager.remove(elemento);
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
            throw new RuntimeException("Errore durante l'eliminazione dell'elemento: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica se un elemento esiste per ISBN
     * @param isbn codice ISBN da verificare
     * @return true se l'elemento esiste, false altrimenti
     */
    public boolean existsByIsbn(String isbn) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(e) FROM ElementoCatalogo e WHERE e.isbn = :isbn", Long.class);
            query.setParameter("isbn", isbn);
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la verifica esistenza ISBN: " + e.getMessage(), e);
        }
    }
}