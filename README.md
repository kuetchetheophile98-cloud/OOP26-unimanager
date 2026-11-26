# UniManager

Applicazione Java per la gestione degli esami di un ateneo: studenti, corsi, appelli, iscrizioni, voti e medie.

Progetto del corso di Programmazione ad Oggetti, Università di Bologna.

## Requisiti

- JDK 17 o successivo
- Gradle

## Comandi

- `gradle run` avvia l'applicazione
- `gradle test` esegue i test

## Struttura

- `src/main/java`: codice, diviso nei package `model`, `controller` e `view` (MVC)
- `src/test/java`: test JUnit 5
- `report`: relazione (`relazione.pdf` e sorgente LaTeX)

## Classi principali

- `University`: modello, contiene studenti, corsi, appelli e voti e applica le regole del dominio
- `UniManagerController`: traduce le azioni della vista in operazioni sul modello
- `MainFrame`: finestra Swing con una scheda per area (studenti, corsi, appelli, voti e medie)
- `AverageCalculator`: strategia per le medie (`ArithmeticAverage`, `WeightedAverage`)

Il codice è scritto in inglese; i testi mostrati all'utente nell'interfaccia sono in italiano.
