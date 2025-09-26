package it.epicode;

import it.epicode.ui.ConsoleUI;

/**
 * Classe principale per avviare il sistema di gestione bibliotecario
 */
public class Main {
    
    /**
     * Metodo main per avviare l'applicazione
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        System.out.println("Avvio del Sistema di Gestione Bibliotecario...");
        
        try {
            // Avvia l'interfaccia utente console
            ConsoleUI consoleUI = new ConsoleUI();
            consoleUI.avvia();
            
        } catch (Exception e) {
            System.err.println("Errore critico nell'avvio dell'applicazione: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
        
        System.out.println("Sistema terminato correttamente.");
    }
}