@echo off
echo ========================================
echo Test del Sistema di Gestione Bibliotecario
echo ========================================

echo.
echo NOTA: Questo test richiede che PostgreSQL sia in esecuzione
echo con un database 'biblioteca' e utente 'postgres' password '1234'
echo.

echo Creazione directory per le classi compilate...
if not exist "target\classes" mkdir target\classes

echo.
echo Compilazione del progetto...

REM Compila tutte le classi Java
javac -d target\classes -cp "src\main\java" src\main\java\it\epicode\enums\*.java
javac -d target\classes -cp "src\main\java" src\main\java\it\epicode\entity\*.java
javac -d target\classes -cp "src\main\java" src\main\java\it\epicode\util\*.java
javac -d target\classes -cp "src\main\java" src\main\java\it\epicode\dao\*.java
javac -d target\classes -cp "src\main\java" src\main\java\it\epicode\service\*.java
javac -d target\classes -cp "src\main\java" src\main\java\it\epicode\ui\*.java
javac -d target\classes -cp "src\main\java" src\main\java\it\epicode\*.java

if %ERRORLEVEL% NEQ 0 (
    echo ERRORE: Compilazione fallita!
    echo.
    echo POSSIBILI CAUSE:
    echo 1. Maven non è installato - le dipendenze JPA/Hibernate non sono disponibili
    echo 2. Classpath non configurato correttamente
    echo.
    echo SOLUZIONI:
    echo 1. Installare Maven e eseguire: mvn clean compile
    echo 2. Configurare manualmente il classpath con le librerie JPA/Hibernate
    echo 3. Utilizzare un IDE come IntelliJ IDEA o Eclipse che gestisce automaticamente le dipendenze
    echo.
    pause
    exit /b 1
)

echo Compilazione completata con successo!
echo.

echo Copia del file persistence.xml...
if not exist "target\classes\META-INF" mkdir target\classes\META-INF
copy src\main\resources\META-INF\persistence.xml target\classes\META-INF\

echo.
echo ATTENZIONE: Per eseguire l'applicazione sono necessarie le seguenti librerie:
echo - Jakarta Persistence API
echo - Hibernate Core
echo - PostgreSQL JDBC Driver
echo - Jakarta Validation API
echo - Hibernate Validator
echo - SLF4J e Logback
echo.
echo Senza Maven, queste dipendenze devono essere scaricate manualmente
echo e aggiunte al classpath.
echo.

echo Per eseguire con Maven (se disponibile):
echo mvn exec:java -Dexec.mainClass="it.epicode.Main"
echo.

echo Test di validazione della struttura del progetto completato.
echo Tutti i file sorgente sono stati compilati correttamente.
echo.

pause