package it.epicode.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Classe di utilità per la gestione di JPA
 */
public class JPAUtil {

    private static EntityManagerFactory entityManagerFactory;

    static {
        try {
            // Inizializza l'EntityManagerFactory
            entityManagerFactory = Persistence.createEntityManagerFactory("catalogoBibliotecario");
        } catch (Exception e) {
            System.err.println("Errore durante l'inizializzazione di JPA: " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Ottiene un nuovo EntityManager
     * @return EntityManager
     */
    public static EntityManager getEntityManager() {
        if (entityManagerFactory == null) {
            throw new IllegalStateException("EntityManagerFactory non inizializzato");
        }
        return entityManagerFactory.createEntityManager();
    }

    /**
     * Chiude l'EntityManagerFactory
     */
    public static void closeEntityManagerFactory() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }

    /**
     * Verifica se l'EntityManagerFactory è aperto
     * @return true se è aperto, false altrimenti
     */
    public static boolean isOpen() {
        return entityManagerFactory != null && entityManagerFactory.isOpen();
    }
}