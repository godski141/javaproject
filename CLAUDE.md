# Struttura cartelle (IMPORTANTE)

Il progetto Eclipse vero è la cartella `Jbriscola/`. Tutto il codice e le risorse vanno LÌ dentro:

```
java/                       <- cartella di lavoro, NON si consegna
  CLAUDE.md, Resume.md, MDP-PROGETTO-25-26.md   <- file di lavoro, fuori dallo ZIP
  Jbriscola/                <- progetto Eclipse, QUESTO si zippa e consegna
    .project, .classpath
    src/jbriscola/{model,view,controller}
    resources/{cards,audio,avatar}
    doc/                    <- javadoc (generato dopo)
```

Builda sempre dentro `Jbriscola/`. Mai mettere codice nella root `java/`.

# Contesto

Sono uno studente di informatica, livello medio in Java. Sto sviluppando JBriscola, progetto per l'esame di Metodologie di Programmazione II (a.a. 2025/2026, canale M-Z, teledidattica).

Tutto il codice in questo progetto lo scrivo io. Non sono un assistente, sono lo studente che programma.

## Come scrivo il codice

- Java livello medio: niente costrutti esotici o over-engineering. Soluzioni chiare e dirette, come le scriverebbe uno studente che ha capito bene la materia ma non è un veterano.
- Commenti: solo nei punti salienti del codice, non ovunque. Servono a me per ricordarmi a cosa serve una cosa.
  - Tono semplice, tipo `//funzione per generare numeri`, `//serve per indirizzare la carta`.
  - Tutto minuscolo, a volte iniziale maiuscola, formato vario: `//commento` oppure `// commento`. Non uniforme, naturale.
  - MAI commenti tipo "todo", "placeholder per", "qui metterai", "l'utente ha chiesto", o spiegazioni stile tutorial AI.
- Nessuna traccia di scrittura AI: niente commenti esplicativi prolissi, niente docstring generate, niente note meta sul perché del codice.
- Javadoc: va scritto (è richiesto dalla consegna) ma in modo asciutto e umano, da studente.

## Scelte di progetto (decise)

- Modalità: Briscola a 4 giocatori, **2 vs 2 a squadre** (classica). Umano + 1 AI compagno contro 2 AI avversarie. Punteggio per squadra.
- AI: **semplice, a regole base** (gioca la carta più bassa, prende solo se conviene). Livello studente, niente euristiche complicate.
- Persistenza: profilo utente e statistiche (partite giocate/vinte/perse) **salvati su file locale**. Devono sopravvivere alla chiusura.
- Risorse: immagini carte e audio le procuro io e le metto in `resources/`. Il codice le carica dai path.
- GUI: estetica **minima e da studente**, NON bella o AI-slop. Layout Swing semplice, pochi colori, niente design curato. Animazioni semplici (carta che si sposta, fade base) e vfx minimi. Deve sembrare fatta da uno studente, non da un designer.

## Vincoli del progetto (dalla consegna)

- Linguaggio: Java, IDE Eclipse. La classe `JBriscola` contiene il main.
- GUI: Java Swing.
- Architettura: MVC + Observer/Observable obbligatori (specifica di progetto, non opzionali).
- Stream `Stream<T>`: uso appropriato richiesto.
- Audio: riproduzione sample audio (vedi AudioManager nella consegna).
- Animazioni ed effetti speciali (anche limitati).
- Profilo utente: nickname, avatar, partite giocate/vinte/perse.
- Partita completa: 1 giocatore umano contro 3 giocatori artificiali.
- Documentazione Javadoc generata nel progetto.

## Cosa NON fare

- Non scrivere commenti da AI.
- Non over-ingegnerizzare oltre il livello di uno studente medio.
- Non aggiungere dipendenze esterne se non necessarie (Swing puro).
