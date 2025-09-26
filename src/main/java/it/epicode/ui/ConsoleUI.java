package it.epicode.ui;

import it.epicode.entity.*;
import it.epicode.enums.Periodicita;
import it.epicode.service.CatalogoService;
import it.epicode.service.PrestitoService;
import it.epicode.service.UtenteService;
import it.epicode.util.JPAUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interfaccia utente console per il sistema di gestione bibliotecario
 */
public class ConsoleUI {

    private final Scanner scanner;
    private final CatalogoService catalogoService;
    private final PrestitoService prestitoService;
    private final UtenteService utenteService;
    private final DateTimeFormatter dateFormatter;

    /**
     * Costruttore
     */
    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.catalogoService = new CatalogoService();
        this.prestitoService = new PrestitoService();
        this.utenteService = new UtenteService();
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    }

    /**
     * Avvia l'interfaccia utente
     */
    public void avvia() {
        System.out.println("=== SISTEMA DI GESTIONE BIBLIOTECARIO ===");
        System.out.println("Benvenuto nel catalogo bibliotecario!");
        
        boolean continua = true;
        while (continua) {
            try {
                mostraMenuPrincipale();
                int scelta = leggiIntero("Inserisci la tua scelta: ");
                
                switch (scelta) {
                    case 1 -> gestisciCatalogo();
                    case 2 -> gestisciUtenti();
                    case 3 -> gestisciPrestiti();
                    case 4 -> effettuaRicerche();
                    case 5 -> visualizzaReport();
                    case 0 -> {
                        continua = false;
                        System.out.println("Arrivederci!");
                    }
                    default -> System.out.println("Scelta non valida. Riprova.");
                }
            } catch (Exception e) {
                System.err.println("Errore: " + e.getMessage());
                System.out.println("Premi INVIO per continuare...");
                scanner.nextLine();
            }
        }
        
        // Chiusura risorse
        catalogoService.close();
        prestitoService.close();
        utenteService.close();
        JPAUtil.closeEntityManagerFactory();
    }

    /**
     * Mostra il menu principale
     */
    private void mostraMenuPrincipale() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("MENU PRINCIPALE");
        System.out.println("=".repeat(50));
        System.out.println("1. Gestione Catalogo");
        System.out.println("2. Gestione Utenti");
        System.out.println("3. Gestione Prestiti");
        System.out.println("4. Ricerche");
        System.out.println("5. Report");
        System.out.println("0. Esci");
        System.out.println("=".repeat(50));
    }

    /**
     * Gestisce le operazioni del catalogo
     */
    private void gestisciCatalogo() {
        boolean continua = true;
        while (continua) {
            System.out.println("\n--- GESTIONE CATALOGO ---");
            System.out.println("1. Aggiungi Libro");
            System.out.println("2. Aggiungi Rivista");
            System.out.println("3. Rimuovi Elemento");
            System.out.println("4. Visualizza Catalogo");
            System.out.println("0. Torna al Menu Principale");
            
            int scelta = leggiIntero("Scelta: ");
            
            switch (scelta) {
                case 1 -> aggiungiLibro();
                case 2 -> aggiungiRivista();
                case 3 -> rimuoviElemento();
                case 4 -> visualizzaCatalogo();
                case 0 -> continua = false;
                default -> System.out.println("Scelta non valida.");
            }
        }
    }

    /**
     * Aggiunge un nuovo libro al catalogo
     */
    private void aggiungiLibro() {
        System.out.println("\n--- AGGIUNGI LIBRO ---");
        
        String isbn = leggiStringa("ISBN: ");
        String titolo = leggiStringa("Titolo: ");
        Integer anno = leggiIntero("Anno di pubblicazione: ");
        Integer pagine = leggiIntero("Numero di pagine: ");
        String autore = leggiStringa("Autore: ");
        String genere = leggiStringa("Genere: ");
        
        try {
            Libro libro = new Libro(isbn, titolo, anno, pagine, autore, genere);
            catalogoService.aggiungiElemento(libro);
        } catch (Exception e) {
            System.err.println("Errore nell'aggiunta del libro: " + e.getMessage());
        }
    }

    /**
     * Aggiunge una nuova rivista al catalogo
     */
    private void aggiungiRivista() {
        System.out.println("\n--- AGGIUNGI RIVISTA ---");
        
        String isbn = leggiStringa("ISBN: ");
        String titolo = leggiStringa("Titolo: ");
        Integer anno = leggiIntero("Anno di pubblicazione: ");
        Integer pagine = leggiIntero("Numero di pagine: ");
        
        System.out.println("Periodicità:");
        System.out.println("1. Settimanale");
        System.out.println("2. Mensile");
        System.out.println("3. Semestrale");
        
        int sceltaPeriodicita = leggiIntero("Scelta periodicità: ");
        Periodicita periodicita = switch (sceltaPeriodicita) {
            case 1 -> Periodicita.SETTIMANALE;
            case 2 -> Periodicita.MENSILE;
            case 3 -> Periodicita.SEMESTRALE;
            default -> {
                System.out.println("Scelta non valida, impostata periodicità mensile.");
                yield Periodicita.MENSILE;
            }
        };
        
        try {
            Rivista rivista = new Rivista(isbn, titolo, anno, pagine, periodicita);
            catalogoService.aggiungiElemento(rivista);
        } catch (Exception e) {
            System.err.println("Errore nell'aggiunta della rivista: " + e.getMessage());
        }
    }

    /**
     * Rimuove un elemento dal catalogo
     */
    private void rimuoviElemento() {
        System.out.println("\n--- RIMUOVI ELEMENTO ---");
        String isbn = leggiStringa("ISBN dell'elemento da rimuovere: ");
        
        try {
            // Verifica se l'elemento è in prestito
            if (prestitoService.isElementoInPrestito(isbn)) {
                System.out.println("ATTENZIONE: L'elemento è attualmente in prestito e non può essere rimosso.");
                return;
            }
            
            catalogoService.rimuoviElemento(isbn);
        } catch (Exception e) {
            System.err.println("Errore nella rimozione: " + e.getMessage());
        }
    }

    /**
     * Visualizza tutto il catalogo
     */
    private void visualizzaCatalogo() {
        System.out.println("\n--- CATALOGO COMPLETO ---");
        
        try {
            List<ElementoCatalogo> elementi = catalogoService.ottieniTuttiGliElementi();
            
            if (elementi.isEmpty()) {
                System.out.println("Il catalogo è vuoto.");
                return;
            }
            
            for (ElementoCatalogo elemento : elementi) {
                System.out.println("-".repeat(40));
                System.out.println("ISBN: " + elemento.getIsbn());
                System.out.println("Titolo: " + elemento.getTitolo());
                System.out.println("Anno: " + elemento.getAnnoPubblicazione());
                System.out.println("Pagine: " + elemento.getNumeroPagine());
                
                if (elemento instanceof Libro libro) {
                    System.out.println("Tipo: Libro");
                    System.out.println("Autore: " + libro.getAutore());
                    System.out.println("Genere: " + libro.getGenere());
                } else if (elemento instanceof Rivista rivista) {
                    System.out.println("Tipo: Rivista");
                    System.out.println("Periodicità: " + rivista.getPeriodicita());
                }
                
                // Verifica se è in prestito
                if (prestitoService.isElementoInPrestito(elemento.getIsbn())) {
                    System.out.println("Stato: IN PRESTITO");
                } else {
                    System.out.println("Stato: DISPONIBILE");
                }
            }
            System.out.println("-".repeat(40));
            
        } catch (Exception e) {
            System.err.println("Errore nella visualizzazione del catalogo: " + e.getMessage());
        }
    }

    /**
     * Gestisce le operazioni sugli utenti
     */
    private void gestisciUtenti() {
        boolean continua = true;
        while (continua) {
            System.out.println("\n--- GESTIONE UTENTI ---");
            System.out.println("1. Registra Nuovo Utente");
            System.out.println("2. Cerca Utente");
            System.out.println("3. Visualizza Tutti gli Utenti");
            System.out.println("0. Torna al Menu Principale");
            
            int scelta = leggiIntero("Scelta: ");
            
            switch (scelta) {
                case 1 -> registraUtente();
                case 2 -> cercaUtente();
                case 3 -> visualizzaUtenti();
                case 0 -> continua = false;
                default -> System.out.println("Scelta non valida.");
            }
        }
    }

    /**
     * Registra un nuovo utente
     */
    private void registraUtente() {
        System.out.println("\n--- REGISTRA UTENTE ---");
        
        String numeroTessera = leggiStringa("Numero tessera: ");
        String nome = leggiStringa("Nome: ");
        String cognome = leggiStringa("Cognome: ");
        LocalDate dataNascita = leggiData("Data di nascita (dd/MM/yyyy): ");
        
        try {
            utenteService.registraUtente(numeroTessera, nome, cognome, dataNascita);
        } catch (Exception e) {
            System.err.println("Errore nella registrazione: " + e.getMessage());
        }
    }

    /**
     * Cerca un utente per numero tessera
     */
    private void cercaUtente() {
        System.out.println("\n--- CERCA UTENTE ---");
        String numeroTessera = leggiStringa("Numero tessera: ");
        
        try {
            Optional<Utente> utenteOpt = utenteService.cercaUtente(numeroTessera);
            
            if (utenteOpt.isPresent()) {
                Utente utente = utenteOpt.get();
                System.out.println("Utente trovato:");
                System.out.println("Tessera: " + utente.getNumeroTessera());
                System.out.println("Nome: " + utente.getNome() + " " + utente.getCognome());
                System.out.println("Data di nascita: " + utente.getDataNascita().format(dateFormatter));
                System.out.println("Età: " + utenteService.calcolaEta(utente) + " anni");
            } else {
                System.out.println("Utente non trovato.");
            }
        } catch (Exception e) {
            System.err.println("Errore nella ricerca: " + e.getMessage());
        }
    }

    /**
     * Visualizza tutti gli utenti
     */
    private void visualizzaUtenti() {
        System.out.println("\n--- TUTTI GLI UTENTI ---");
        
        try {
            List<Utente> utenti = utenteService.ottieniTuttiGliUtenti();
            
            if (utenti.isEmpty()) {
                System.out.println("Nessun utente registrato.");
                return;
            }
            
            for (Utente utente : utenti) {
                System.out.println("-".repeat(30));
                System.out.println("Tessera: " + utente.getNumeroTessera());
                System.out.println("Nome: " + utente.getNome() + " " + utente.getCognome());
                System.out.println("Data nascita: " + utente.getDataNascita().format(dateFormatter));
            }
            System.out.println("-".repeat(30));
            
        } catch (Exception e) {
            System.err.println("Errore nella visualizzazione utenti: " + e.getMessage());
        }
    }

    /**
     * Gestisce le operazioni sui prestiti
     */
    private void gestisciPrestiti() {
        boolean continua = true;
        while (continua) {
            System.out.println("\n--- GESTIONE PRESTITI ---");
            System.out.println("1. Registra Prestito");
            System.out.println("2. Registra Restituzione");
            System.out.println("3. Visualizza Prestiti Attivi");
            System.out.println("4. Visualizza Prestiti Scaduti");
            System.out.println("0. Torna al Menu Principale");
            
            int scelta = leggiIntero("Scelta: ");
            
            switch (scelta) {
                case 1 -> registraPrestito();
                case 2 -> registraRestituzione();
                case 3 -> visualizzaPrestitiAttivi();
                case 4 -> visualizzaPrestitiScaduti();
                case 0 -> continua = false;
                default -> System.out.println("Scelta non valida.");
            }
        }
    }

    /**
     * Registra un nuovo prestito
     */
    private void registraPrestito() {
        System.out.println("\n--- REGISTRA PRESTITO ---");
        
        String numeroTessera = leggiStringa("Numero tessera utente: ");
        String isbn = leggiStringa("ISBN elemento da prestare: ");
        
        System.out.println("Vuoi utilizzare la data odierna? (s/n)");
        String risposta = leggiStringa("").toLowerCase();
        
        LocalDate dataInizio;
        if (risposta.equals("s") || risposta.equals("si")) {
            dataInizio = LocalDate.now();
        } else {
            dataInizio = leggiData("Data inizio prestito (dd/MM/yyyy): ");
        }
        
        try {
            Prestito prestito = prestitoService.registraPrestito(numeroTessera, isbn, dataInizio);
            System.out.println("Data restituzione prevista: " + 
                             prestito.getDataRestituzionePrevista().format(dateFormatter));
        } catch (Exception e) {
            System.err.println("Errore nella registrazione del prestito: " + e.getMessage());
        }
    }

    /**
     * Registra la restituzione di un prestito
     */
    private void registraRestituzione() {
        System.out.println("\n--- REGISTRA RESTITUZIONE ---");
        
        // Prima mostra i prestiti attivi dell'utente
        String numeroTessera = leggiStringa("Numero tessera utente: ");
        
        try {
            List<Prestito> prestitiAttivi = prestitoService.trovaElementiInPrestitoPerUtente(numeroTessera);
            
            if (prestitiAttivi.isEmpty()) {
                System.out.println("L'utente non ha prestiti attivi.");
                return;
            }
            
            System.out.println("Prestiti attivi:");
            for (int i = 0; i < prestitiAttivi.size(); i++) {
                Prestito p = prestitiAttivi.get(i);
                System.out.println((i + 1) + ". ID: " + p.getId() + 
                                 " - " + p.getElementoPrestato().getTitolo() + 
                                 " (Scadenza: " + p.getDataRestituzionePrevista().format(dateFormatter) + ")");
            }
            
            int scelta = leggiIntero("Seleziona il prestito da restituire (numero): ");
            
            if (scelta < 1 || scelta > prestitiAttivi.size()) {
                System.out.println("Selezione non valida.");
                return;
            }
            
            Prestito prestitoSelezionato = prestitiAttivi.get(scelta - 1);
            
            System.out.println("Vuoi utilizzare la data odierna per la restituzione? (s/n)");
            String risposta = leggiStringa("").toLowerCase();
            
            LocalDate dataRestituzione;
            if (risposta.equals("s") || risposta.equals("si")) {
                dataRestituzione = LocalDate.now();
            } else {
                dataRestituzione = leggiData("Data restituzione (dd/MM/yyyy): ");
            }
            
            prestitoService.registraRestituzione(prestitoSelezionato.getId(), dataRestituzione);
            
            // Calcola eventuale ritardo
            long giorniRitardo = prestitoService.calcolaGiorniRitardo(prestitoSelezionato);
            if (giorniRitardo > 0) {
                System.out.println("ATTENZIONE: Restituzione in ritardo di " + giorniRitardo + " giorni!");
            }
            
        } catch (Exception e) {
            System.err.println("Errore nella registrazione della restituzione: " + e.getMessage());
        }
    }

    /**
     * Visualizza tutti i prestiti attivi
     */
    private void visualizzaPrestitiAttivi() {
        System.out.println("\n--- PRESTITI ATTIVI ---");
        
        try {
            List<Prestito> prestiti = prestitoService.ottieniTuttiIPrestiti();
            List<Prestito> prestitiAttivi = prestiti.stream()
                    .filter(Prestito::isAttivo)
                    .toList();
            
            if (prestitiAttivi.isEmpty()) {
                System.out.println("Nessun prestito attivo.");
                return;
            }
            
            for (Prestito prestito : prestitiAttivi) {
                System.out.println("-".repeat(40));
                System.out.println("ID Prestito: " + prestito.getId());
                System.out.println("Utente: " + prestito.getUtente().getNome() + " " + 
                                 prestito.getUtente().getCognome() + 
                                 " (Tessera: " + prestito.getUtente().getNumeroTessera() + ")");
                System.out.println("Elemento: " + prestito.getElementoPrestato().getTitolo() + 
                                 " (ISBN: " + prestito.getElementoPrestato().getIsbn() + ")");
                System.out.println("Data inizio: " + prestito.getDataInizioPrestito().format(dateFormatter));
                System.out.println("Data scadenza: " + prestito.getDataRestituzionePrevista().format(dateFormatter));
                
                if (prestito.isScaduto()) {
                    long giorniRitardo = prestitoService.calcolaGiorniRitardo(prestito);
                    System.out.println("STATO: SCADUTO (" + giorniRitardo + " giorni di ritardo)");
                } else {
                    System.out.println("STATO: ATTIVO");
                }
            }
            System.out.println("-".repeat(40));
            
        } catch (Exception e) {
            System.err.println("Errore nella visualizzazione dei prestiti attivi: " + e.getMessage());
        }
    }

    /**
     * Visualizza i prestiti scaduti
     */
    private void visualizzaPrestitiScaduti() {
        System.out.println("\n--- PRESTITI SCADUTI ---");
        
        try {
            List<Prestito> prestitiScaduti = prestitoService.trovaPrestitiScaduti();
            
            if (prestitiScaduti.isEmpty()) {
                System.out.println("Nessun prestito scaduto.");
                return;
            }
            
            for (Prestito prestito : prestitiScaduti) {
                System.out.println("-".repeat(40));
                System.out.println("ID Prestito: " + prestito.getId());
                System.out.println("Utente: " + prestito.getUtente().getNome() + " " + 
                                 prestito.getUtente().getCognome() + 
                                 " (Tessera: " + prestito.getUtente().getNumeroTessera() + ")");
                System.out.println("Elemento: " + prestito.getElementoPrestato().getTitolo());
                System.out.println("Data scadenza: " + prestito.getDataRestituzionePrevista().format(dateFormatter));
                
                long giorniRitardo = prestitoService.calcolaGiorniRitardo(prestito);
                System.out.println("Giorni di ritardo: " + giorniRitardo);
            }
            System.out.println("-".repeat(40));
            
        } catch (Exception e) {
            System.err.println("Errore nella visualizzazione dei prestiti scaduti: " + e.getMessage());
        }
    }

    /**
     * Effettua ricerche nel catalogo
     */
    private void effettuaRicerche() {
        boolean continua = true;
        while (continua) {
            System.out.println("\n--- RICERCHE ---");
            System.out.println("1. Cerca per ISBN");
            System.out.println("2. Cerca per Anno di Pubblicazione");
            System.out.println("3. Cerca per Titolo");
            System.out.println("4. Cerca Libri per Autore");
            System.out.println("5. Prestiti per Utente");
            System.out.println("0. Torna al Menu Principale");
            
            int scelta = leggiIntero("Scelta: ");
            
            switch (scelta) {
                case 1 -> cercaPerIsbn();
                case 2 -> cercaPerAnno();
                case 3 -> cercaPerTitolo();
                case 4 -> cercaPerAutore();
                case 5 -> cercaPrestitiPerUtente();
                case 0 -> continua = false;
                default -> System.out.println("Scelta non valida.");
            }
        }
    }

    /**
     * Cerca un elemento per ISBN
     */
    private void cercaPerIsbn() {
        System.out.println("\n--- CERCA PER ISBN ---");
        String isbn = leggiStringa("ISBN: ");
        
        try {
            Optional<ElementoCatalogo> elementoOpt = catalogoService.cercaPerIsbn(isbn);
            
            if (elementoOpt.isPresent()) {
                ElementoCatalogo elemento = elementoOpt.get();
                System.out.println("Elemento trovato:");
                stampaDettagliElemento(elemento);
            } else {
                System.out.println("Nessun elemento trovato con ISBN: " + isbn);
            }
        } catch (Exception e) {
            System.err.println("Errore nella ricerca: " + e.getMessage());
        }
    }

    /**
     * Cerca elementi per anno di pubblicazione
     */
    private void cercaPerAnno() {
        System.out.println("\n--- CERCA PER ANNO ---");
        Integer anno = leggiIntero("Anno di pubblicazione: ");
        
        try {
            List<ElementoCatalogo> elementi = catalogoService.cercaPerAnnoPubblicazione(anno);
            
            if (elementi.isEmpty()) {
                System.out.println("Nessun elemento trovato per l'anno " + anno);
                return;
            }
            
            System.out.println("Elementi trovati (" + elementi.size() + "):");
            for (ElementoCatalogo elemento : elementi) {
                stampaDettagliElemento(elemento);
                System.out.println("-".repeat(30));
            }
        } catch (Exception e) {
            System.err.println("Errore nella ricerca: " + e.getMessage());
        }
    }

    /**
     * Cerca elementi per titolo
     */
    private void cercaPerTitolo() {
        System.out.println("\n--- CERCA PER TITOLO ---");
        String titolo = leggiStringa("Titolo (anche parziale): ");
        
        try {
            List<ElementoCatalogo> elementi = catalogoService.cercaPerTitolo(titolo);
            
            if (elementi.isEmpty()) {
                System.out.println("Nessun elemento trovato con titolo contenente: " + titolo);
                return;
            }
            
            System.out.println("Elementi trovati (" + elementi.size() + "):");
            for (ElementoCatalogo elemento : elementi) {
                stampaDettagliElemento(elemento);
                System.out.println("-".repeat(30));
            }
        } catch (Exception e) {
            System.err.println("Errore nella ricerca: " + e.getMessage());
        }
    }

    /**
     * Cerca libri per autore
     */
    private void cercaPerAutore() {
        System.out.println("\n--- CERCA LIBRI PER AUTORE ---");
        String autore = leggiStringa("Autore: ");
        
        try {
            List<Libro> libri = catalogoService.cercaLibriPerAutore(autore);
            
            if (libri.isEmpty()) {
                System.out.println("Nessun libro trovato per l'autore: " + autore);
                return;
            }
            
            System.out.println("Libri trovati (" + libri.size() + "):");
            for (Libro libro : libri) {
                stampaDettagliElemento(libro);
                System.out.println("-".repeat(30));
            }
        } catch (Exception e) {
            System.err.println("Errore nella ricerca: " + e.getMessage());
        }
    }

    /**
     * Cerca prestiti per utente
     */
    private void cercaPrestitiPerUtente() {
        System.out.println("\n--- PRESTITI PER UTENTE ---");
        String numeroTessera = leggiStringa("Numero tessera: ");
        
        try {
            List<Prestito> prestiti = prestitoService.trovaTuttiPrestitiPerUtente(numeroTessera);
            
            if (prestiti.isEmpty()) {
                System.out.println("Nessun prestito trovato per l'utente: " + numeroTessera);
                return;
            }
            
            System.out.println("Prestiti trovati (" + prestiti.size() + "):");
            for (Prestito prestito : prestiti) {
                System.out.println("-".repeat(30));
                System.out.println("Elemento: " + prestito.getElementoPrestato().getTitolo());
                System.out.println("Data inizio: " + prestito.getDataInizioPrestito().format(dateFormatter));
                System.out.println("Data scadenza: " + prestito.getDataRestituzionePrevista().format(dateFormatter));
                
                if (prestito.getDataRestituzioneEffettiva() != null) {
                    System.out.println("Data restituzione: " + 
                                     prestito.getDataRestituzioneEffettiva().format(dateFormatter));
                    System.out.println("Stato: RESTITUITO");
                } else {
                    System.out.println("Stato: ATTIVO");
                    if (prestito.isScaduto()) {
                        System.out.println("SCADUTO!");
                    }
                }
            }
            System.out.println("-".repeat(30));
            
        } catch (Exception e) {
            System.err.println("Errore nella ricerca: " + e.getMessage());
        }
    }

    /**
     * Visualizza report statistici
     */
    private void visualizzaReport() {
        System.out.println("\n--- REPORT STATISTICI ---");
        
        try {
            // Statistiche catalogo
            List<ElementoCatalogo> tuttiElementi = catalogoService.ottieniTuttiGliElementi();
            long numLibri = tuttiElementi.stream().filter(e -> e instanceof Libro).count();
            long numRiviste = tuttiElementi.stream().filter(e -> e instanceof Rivista).count();
            
            System.out.println("=== CATALOGO ===");
            System.out.println("Totale elementi: " + tuttiElementi.size());
            System.out.println("Libri: " + numLibri);
            System.out.println("Riviste: " + numRiviste);
            
            // Statistiche utenti
            List<Utente> tuttiUtenti = utenteService.ottieniTuttiGliUtenti();
            System.out.println("\n=== UTENTI ===");
            System.out.println("Totale utenti registrati: " + tuttiUtenti.size());
            
            // Statistiche prestiti
            List<Prestito> tuttiPrestiti = prestitoService.ottieniTuttiIPrestiti();
            long prestitiAttivi = tuttiPrestiti.stream().filter(Prestito::isAttivo).count();
            long prestitiScaduti = prestitoService.trovaPrestitiScaduti().size();
            
            System.out.println("\n=== PRESTITI ===");
            System.out.println("Totale prestiti: " + tuttiPrestiti.size());
            System.out.println("Prestiti attivi: " + prestitiAttivi);
            System.out.println("Prestiti scaduti: " + prestitiScaduti);
            
            // Elementi più prestati (semplificato)
            System.out.println("\n=== ELEMENTI IN PRESTITO ===");
            long elementiInPrestito = tuttiElementi.stream()
                    .filter(e -> prestitoService.isElementoInPrestito(e.getIsbn()))
                    .count();
            System.out.println("Elementi attualmente in prestito: " + elementiInPrestito);
            System.out.println("Elementi disponibili: " + (tuttiElementi.size() - elementiInPrestito));
            
        } catch (Exception e) {
            System.err.println("Errore nella generazione del report: " + e.getMessage());
        }
    }

    /**
     * Stampa i dettagli di un elemento
     */
    private void stampaDettagliElemento(ElementoCatalogo elemento) {
        System.out.println("ISBN: " + elemento.getIsbn());
        System.out.println("Titolo: " + elemento.getTitolo());
        System.out.println("Anno: " + elemento.getAnnoPubblicazione());
        System.out.println("Pagine: " + elemento.getNumeroPagine());
        
        if (elemento instanceof Libro libro) {
            System.out.println("Tipo: Libro");
            System.out.println("Autore: " + libro.getAutore());
            System.out.println("Genere: " + libro.getGenere());
        } else if (elemento instanceof Rivista rivista) {
            System.out.println("Tipo: Rivista");
            System.out.println("Periodicità: " + rivista.getPeriodicita());
        }
        
        if (prestitoService.isElementoInPrestito(elemento.getIsbn())) {
            System.out.println("Stato: IN PRESTITO");
        } else {
            System.out.println("Stato: DISPONIBILE");
        }
    }

    /**
     * Legge una stringa dall'input
     */
    private String leggiStringa(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Legge un intero dall'input
     */
    private Integer leggiIntero(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero valido.");
            }
        }
    }

    /**
     * Legge una data dall'input
     */
    private LocalDate leggiData(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Formato data non valido. Usa dd/MM/yyyy (es: 15/03/1990)");
            }
        }
    }
}