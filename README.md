# Sistema di Gestione Bibliotecario con JPA

## Descrizione del Progetto

Questo progetto implementa un sistema completo di gestione bibliotecario utilizzando **Java Persistence API (JPA)** con **Hibernate** come provider e **PostgreSQL** come database. Il sistema permette di gestire un catalogo di elementi bibliografici (libri e riviste) e i relativi prestiti agli utenti registrati.

## Tecnologie Utilizzate

- **Java 17** - Linguaggio di programmazione
- **Maven** - Gestione delle dipendenze e build
- **JPA (Jakarta Persistence API)** - Mapping oggetto-relazionale
- **Hibernate 6.4.1** - Provider JPA
- **PostgreSQL** - Database relazionale
- **Jakarta Validation** - Validazione dei dati
- **SLF4J + Logback** - Logging
- **C3P0** - Connection pooling

## Struttura del Progetto

```
src/
├── main/
│   ├── java/
│   │   └── it/epicode/
│   │       ├── dao/           # Data Access Objects
│   │       ├── entity/        # Entità JPA
│   │       ├── enums/         # Enumerazioni
│   │       ├── service/       # Servizi business logic
│   │       ├── ui/            # Interfaccia utente console
│   │       ├── util/          # Utilità JPA
│   │       └── Main.java      # Classe principale
│   └── resources/
│       └── META-INF/
│           └── persistence.xml # Configurazione JPA
├── diagramma_er.svg          # Diagramma ER
└── README.md                 # Documentazione
```

## Diagramma ER

![Diagramma ER](diagramma_er.svg)

### Scelte Progettuali del Database

#### 1. Strategia di Ereditarietà: JOINED

Ho scelto la strategia **JOINED** per l'ereditarietà di `ElementoCatalogo` per i seguenti motivi:

- **Normalizzazione**: Evita la duplicazione di dati comuni tra libri e riviste
- **Integrità referenziale**: Mantiene la coerenza dei dati attraverso foreign key
- **Flessibilità**: Facilita l'aggiunta di nuovi tipi di elementi bibliografici
- **Efficienza nelle query specifiche**: Le query su un singolo tipo di elemento sono ottimizzate

**Struttura delle tabelle:**
- `elementi_catalogo`: Contiene i campi comuni (isbn, titolo, anno, pagine)
- `libri`: Contiene i campi specifici dei libri (autore, genere) + FK verso elementi_catalogo
- `riviste`: Contiene i campi specifici delle riviste (periodicità) + FK verso elementi_catalogo

#### 2. Chiavi Primarie

- **ElementoCatalogo**: `isbn` (String) - Identificativo univoco internazionale
- **Utente**: `numeroTessera` (String) - Identificativo univoco della biblioteca
- **Prestito**: `id` (Long) - Chiave surrogata auto-generata per prestiti multipli dello stesso elemento

#### 3. Relazioni

- **Utente ↔ Prestito**: Relazione 1:N (un utente può avere più prestiti)
- **ElementoCatalogo ↔ Prestito**: Relazione 1:N (un elemento può essere prestato più volte nel tempo)
- **Rivista ↔ Periodicità**: Enumerazione per garantire valori consistenti

#### 4. Vincoli e Validazioni

- **Validazione Jakarta**: `@NotBlank`, `@NotNull`, `@Past` per garantire integrità dei dati
- **Vincoli di lunghezza**: Limitazioni appropriate per i campi stringa
- **Vincoli temporali**: Data di nascita deve essere nel passato

## Entità del Sistema

### ElementoCatalogo (Classe Astratta)
```java
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_elemento")
```
- **isbn**: Codice ISBN (Chiave Primaria)
- **titolo**: Titolo dell'opera
- **annoPubblicazione**: Anno di pubblicazione
- **numeroPagine**: Numero di pagine

### Libro
```java
@Entity
@DiscriminatorValue("LIBRO")
```
- Eredita da `ElementoCatalogo`
- **autore**: Autore del libro
- **genere**: Genere letterario

### Rivista
```java
@Entity
@DiscriminatorValue("RIVISTA")
```
- Eredita da `ElementoCatalogo`
- **periodicita**: Frequenza di pubblicazione (enum)

### Utente
- **numeroTessera**: Numero tessera biblioteca (Chiave Primaria)
- **nome**: Nome dell'utente
- **cognome**: Cognome dell'utente
- **dataNascita**: Data di nascita

### Prestito
- **id**: Identificativo prestito (Chiave Primaria auto-generata)
- **utente**: Riferimento all'utente (Many-to-One)
- **elementoPrestato**: Riferimento all'elemento (Many-to-One)
- **dataInizioPrestito**: Data inizio prestito
- **dataRestituzionePrevista**: Data scadenza (calcolata automaticamente +30 giorni)
- **dataRestituzioneEffettiva**: Data restituzione effettiva (nullable)

## Funzionalità Implementate

### 1. Gestione Catalogo
- ✅ Aggiunta nuovo elemento (Libro/Rivista)
- ✅ Rimozione elemento per ISBN (con controllo prestiti attivi)
- ✅ Visualizzazione catalogo completo
- ✅ Aggiornamento elementi esistenti

### 2. Ricerche Avanzate
- ✅ Ricerca per ISBN esatto
- ✅ Ricerca per anno di pubblicazione
- ✅ Ricerca per autore (solo libri)
- ✅ Ricerca per titolo o parte di titolo
- ✅ Elementi in prestito per numero tessera utente
- ✅ Prestiti scaduti e non ancora restituiti

### 3. Gestione Prestiti
- ✅ Registrazione nuovo prestito
- ✅ Registrazione restituzione
- ✅ Calcolo automatico data restituzione prevista (+30 giorni)
- ✅ Controllo prestiti scaduti
- ✅ Verifica disponibilità elementi

### 4. Gestione Utenti
- ✅ Registrazione nuovo utente
- ✅ Ricerca utenti per tessera
- ✅ Visualizzazione tutti gli utenti
- ✅ Calcolo età automatico

### 5. Report e Statistiche
- ✅ Statistiche catalogo (totale elementi, libri, riviste)
- ✅ Statistiche utenti registrati
- ✅ Statistiche prestiti (attivi, scaduti, totali)
- ✅ Elementi disponibili vs in prestito

## Architettura del Software

### Pattern Utilizzati

#### 1. Data Access Object (DAO)
Separazione della logica di accesso ai dati:
- `ElementoCatalogoDAO`
- `UtenteDAO`
- `PrestitoDAO`

#### 2. Service Layer
Logica di business centralizzata:
- `CatalogoService`
- `UtenteService`
- `PrestitoService`

#### 3. Utility Pattern
- `JPAUtil`: Gestione centralizzata dell'EntityManagerFactory

### Gestione delle Transazioni

Tutte le operazioni di scrittura sono gestite con transazioni JPA:
```java
EntityTransaction transaction = em.getTransaction();
try {
    transaction.begin();
    // operazioni
    transaction.commit();
} catch (Exception e) {
    if (transaction.isActive()) {
        transaction.rollback();
    }
    throw e;
}
```

### Validazione dei Dati

- **Validazione a livello entità**: Annotazioni Jakarta Validation
- **Validazione a livello servizio**: Controlli business logic
- **Gestione errori**: Eccezioni specifiche con messaggi informativi

## Configurazione Database

### PostgreSQL Setup
```sql
-- Creare database
CREATE DATABASE biblioteca;

-- Configurazione in persistence.xml
<property name="jakarta.persistence.jdbc.url" 
          value="jdbc:postgresql://localhost:5432/biblioteca"/>
<property name="jakarta.persistence.jdbc.user" value="postgres"/>
<property name="jakarta.persistence.jdbc.password" value="1234"/>
```

### Hibernate Configuration
- **Dialect**: PostgreSQL
- **DDL**: `create-drop` (per sviluppo)
- **Show SQL**: Abilitato per debugging
- **Connection Pool**: C3P0 per gestione connessioni

## Interfaccia Utente

### Console UI
Interfaccia a menu testuale con le seguenti sezioni:
1. **Gestione Catalogo**: CRUD elementi bibliografici
2. **Gestione Utenti**: Registrazione e ricerca utenti
3. **Gestione Prestiti**: Prestiti e restituzioni
4. **Ricerche**: Ricerche avanzate nel catalogo
5. **Report**: Statistiche del sistema

### Caratteristiche UI
- Menu navigabili e intuitivi
- Validazione input utente
- Messaggi di errore informativi
- Formattazione date italiana (dd/MM/yyyy)
- Gestione eccezioni user-friendly

## Come Eseguire il Progetto

### Prerequisiti
1. **Java 17** o superiore
2. **Maven 3.6+**
3. **PostgreSQL** in esecuzione sulla porta 5432
4. Database `biblioteca` creato con utente `postgres` e password `1234`

### Passi per l'esecuzione
```bash
# 1. Clonare il repository
git clone <repository-url>
cd S3-L5

# 2. Compilare il progetto
mvn clean compile

# 3. Eseguire l'applicazione
mvn exec:java -Dexec.mainClass="it.epicode.Main"
```

### Configurazione Database Alternativa
Per modificare la configurazione del database, editare il file:
`src/main/resources/META-INF/persistence.xml`

## Testing e Validazione

### Scenari di Test Consigliati

1. **Test Catalogo**:
   - Aggiungere libri e riviste
   - Verificare ricerche per ISBN, titolo, autore, anno
   - Testare rimozione elementi (con e senza prestiti attivi)

2. **Test Utenti**:
   - Registrare utenti con dati validi/non validi
   - Verificare unicità numero tessera
   - Testare ricerche utenti

3. **Test Prestiti**:
   - Registrare prestiti validi
   - Testare prestiti di elementi già in prestito
   - Verificare calcolo date scadenza
   - Testare restituzioni e calcolo ritardi

4. **Test Integrità**:
   - Tentare eliminazione utenti con prestiti attivi
   - Verificare vincoli di integrità referenziale
   - Testare rollback transazioni in caso di errore

## Possibili Estensioni Future

1. **Interfaccia Web**: Sviluppo di una UI web con Spring Boot
2. **API REST**: Esposizione delle funzionalità tramite REST API
3. **Notifiche**: Sistema di notifiche per prestiti in scadenza
4. **Multa**: Calcolo automatico multe per ritardi
5. **Prenotazioni**: Sistema di prenotazione elementi in prestito
6. **Catalogo Avanzato**: Supporto per DVD, audiolibri, e-book
7. **Reporting Avanzato**: Dashboard con grafici e statistiche dettagliate

## Autore

Progetto sviluppato per il corso EPICODE - Modulo Java Backend Development.

---

*Questo README fornisce una panoramica completa del sistema. Per dettagli implementativi specifici, consultare i commenti nel codice sorgente.*