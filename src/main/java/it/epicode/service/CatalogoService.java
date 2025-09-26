package it.epicode.service;

import it.epicode.dao.ElementoCatalogoDAO;
import it.epicode.entity.ElementoCatalogo;
import it.epicode.entity.Libro;
import it.epicode.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Servizio per la gestione del catalogo bibliotecario
 */
public class CatalogoService {

    private final ElementoCatalogoDAO elementoCatalogoDAO;
    private final EntityManager entityManager;

    /**
     * Costruttore
     */
    public CatalogoService() {
        this.entityManager = JPAUtil.getEntityManager();
        this.elementoCatalogoDAO = new ElementoCatalogoDAO(entityManager);
    }

    /**
     * Aggiunge un nuovo elemento al catalogo
     * @param elemento elemento da aggiungere
     * @throws IllegalArgumentException se l'ISBN esiste già
     */
    public void aggiungiElemento(ElementoCatalogo elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("L'elemento non può essere null");
        }
        
        if (elementoCatalogoDAO.existsByIsbn(elemento.getIsbn())) {
            throw new IllegalArgumentException("Esiste già un elemento con ISBN: " + elemento.getIsbn());
        }
        
        elementoCatalogoDAO.save(elemento);
        System.out.println("Elemento aggiunto con successo: " + elemento.getTitolo());
    }

    /**
     * Rimuove un elemento dal catalogo per ISBN
     * @param isbn ISBN dell'elemento da rimuovere
     * @return true se l'elemento è stato rimosso, false se non trovato
     */
    public boolean rimuoviElemento(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ISBN non può essere vuoto");
        }
        
        boolean rimosso = elementoCatalogoDAO.deleteByIsbn(isbn);
        if (rimosso) {
            System.out.println("Elemento con ISBN " + isbn + " rimosso con successo");
        } else {
            System.out.println("Nessun elemento trovato con ISBN: " + isbn);
        }
        return rimosso;
    }

    /**
     * Cerca un elemento per ISBN esatto
     * @param isbn ISBN dell'elemento da cercare
     * @return Optional contenente l'elemento se trovato
     */
    public Optional<ElementoCatalogo> cercaPerIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ISBN non può essere vuoto");
        }
        
        return elementoCatalogoDAO.findByIsbn(isbn);
    }

    /**
     * Cerca elementi per anno di pubblicazione
     * @param anno anno di pubblicazione
     * @return lista degli elementi pubblicati nell'anno specificato
     */
    public List<ElementoCatalogo> cercaPerAnnoPubblicazione(Integer anno) {
        if (anno == null || anno < 1000) {
            throw new IllegalArgumentException("L'anno deve essere valido");
        }
        
        return elementoCatalogoDAO.findByAnnoPubblicazione(anno);
    }

    /**
     * Cerca elementi per titolo o parte di titolo
     * @param titolo titolo o parte del titolo da cercare
     * @return lista degli elementi che contengono il titolo specificato
     */
    public List<ElementoCatalogo> cercaPerTitolo(String titolo) {
        if (titolo == null || titolo.trim().isEmpty()) {
            throw new IllegalArgumentException("Il titolo non può essere vuoto");
        }
        
        return elementoCatalogoDAO.findByTitolo(titolo);
    }

    /**
     * Cerca libri per autore
     * @param autore nome dell'autore
     * @return lista dei libri dell'autore specificato
     */
    public List<Libro> cercaLibriPerAutore(String autore) {
        if (autore == null || autore.trim().isEmpty()) {
            throw new IllegalArgumentException("L'autore non può essere vuoto");
        }
        
        return elementoCatalogoDAO.findLibriByAutore(autore);
    }

    /**
     * Ottiene tutti gli elementi del catalogo
     * @return lista di tutti gli elementi
     */
    public List<ElementoCatalogo> ottieniTuttiGliElementi() {
        return elementoCatalogoDAO.findAll();
    }

    /**
     * Verifica se un elemento esiste per ISBN
     * @param isbn ISBN da verificare
     * @return true se l'elemento esiste, false altrimenti
     */
    public boolean esisteElemento(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return false;
        }
        
        return elementoCatalogoDAO.existsByIsbn(isbn);
    }

    /**
     * Aggiorna un elemento del catalogo
     * @param elemento elemento da aggiornare
     * @return elemento aggiornato
     */
    public ElementoCatalogo aggiornaElemento(ElementoCatalogo elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("L'elemento non può essere null");
        }
        
        if (!elementoCatalogoDAO.existsByIsbn(elemento.getIsbn())) {
            throw new IllegalArgumentException("Elemento con ISBN " + elemento.getIsbn() + " non trovato");
        }
        
        return elementoCatalogoDAO.update(elemento);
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