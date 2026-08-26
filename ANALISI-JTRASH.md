# Analisi progetto di riferimento — JTrash (Lorenzo Sabatino)

Repo clonato in `../_ref_jtrash/` (fuori da Jbriscola, è solo riferimento, NON si consegna). Stesso corso, stesso prof (Faralli), stessa consegna → ottimo metro di paragone per JBriscola.

## Struttura della consegna (replico questa)

```
JTrash/
  JTrashRelazione.pdf      <- relazione finale (PDF)
  Relazione.tex + Sezioni/ <- sorgente LaTeX della relazione
  Figure/                  <- immagini per la relazione (screenshot, diagramma MVC)
  src/JTrash/
    src/{model,view,controller}
    bin/
    assets/{audio,avatar,cards,icon,modality}
    javadoc/               <- javadoc generato DENTRO il progetto
```

Cose da imitare per JBriscola:
- **javadoc/** generata dentro il progetto Eclipse (la consegna lo chiede esplicitamente).
- **relazione** con frontespizio Sapienza + sezioni: Introduzione, Decisioni di Progettazione (una sottosezione per OGNI specifica), Design Pattern, uso degli Stream, note.
- **assets/** con sottocartelle (io ho già resources/{cards,audio,avatar}).
- mettere screenshot del gioco e un **diagramma MVC** nella relazione.

## Architettura: cosa fa lui vs cosa faccio io

| Aspetto | JTrash (lui) | JBriscola (io) | Nota |
|---|---|---|---|
| MVC | model/view/controller | uguale | ok |
| Observer | `java.util.Observable` (DEPRECATO) + Giocatore osservabile, PlayerPanel observer | Observer/Observable **fatti a mano** | il mio è meglio: la classe std è deprecata da Java 9 |
| Game loop | `while` con `Thread.sleep` su SwingWorker (thread a parte) | `javax.swing.Timer` che concatena le mosse AI | il mio è più semplice e sicuro con Swing |
| Persistenza | JSON con libreria esterna `json.jar` | file **.properties** (Swing puro, zero dipendenze) | il mio non aggiunge jar esterni |
| Schermate | una JFrame, swap di `setContentPane` | una JFrame con **CardLayout** | equivalenti |
| Singleton | TrashGame, MainView, AudioManager singleton | per ora non uso singleton | valuto AudioManager singleton (come consegna) |
| main | `controller.JTrash` | `view.JBriscola` | la consegna vuole solo che la classe JBriscola abbia il main |
| Carte | enum gigante con tutte le 52 carte | classe Carta(seme, valore) + Mazzo con Stream | il mio è più compatto |

## Cose utili da prendere

1. **AudioManager** (la sua versione è quella della consegna + extra): musica di sottofondo in loop con `LineListener` che riparte a fine clip, `setVolume` con `MASTER_GAIN`, flag `isMuted`, singleton. Quando faccio l'audio mi ispiro a questo ma in versione più semplice.
2. **Struttura relazione**: la sua `progettazione.tex` ha una sottosezione per ogni specifica. Copio l'impianto (non il testo) per la mia relazione.
3. **javadoc in inglese con @author**: lui mette `@author Lorenzo Sabatino` ovunque. Io scrivo javadoc asciutto; valuto se mettere @author (mio nome) almeno sulle classi principali.
4. **icon.png** come icona della finestra (`setIconImage`): dettaglio carino, facile da aggiungere.

## Cose da NON copiare

- Niente libreria JSON esterna (resto su properties, Swing puro come da mio CLAUDE.md).
- Niente `java.util.Observable` deprecata (tengo la mia).
- Niente estetica "futuristica" curata: la mia GUI resta minima e da studente.
- Non copiare codice/testo: solo studiare l'impianto. (Plagio = consegne annullate.)

## Differenza di gioco

JTrash e JBriscola sono giochi diversi (Trash vs Briscola), quindi la logica del model è per forza diversa. Il valore del riferimento sta nell'**impianto** (MVC, observer, persistenza, struttura consegna, relazione), non nella logica di gioco.
