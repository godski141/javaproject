# JBriscola — Piano di studio per l'orale (5 giorni)

Documento di lavoro. NON va nello ZIP di consegna (come CLAUDE.md e Resume.md).
Lo sviluppiamo pezzo per pezzo: qui sotto c'è la base, le sezioni segnate **[da approfondire]** le riempiamo nei prossimi giorni.

---

## 0. Ce la faccio in 5 giorni?

Sì, e con margine. I numeri del progetto:

| | file | righe |
|---|---|---|
| `model` | 12 | 796 |
| `view` | 5 | 637 |
| `controller` | 2 | 183 |
| `observer` | 2 | 40 |
| **totale** | **21** | **1656** |

Ma le righe che devi davvero *padroneggiare* sono molte meno. Il cuore dell'orale sono 4 file, **482 righe**:

- `Partita.java` (168) — il motore
- `GameController.java` (137) — il flusso dei turni
- `Tavolo.java` (105) — le regole della presa
- `GiocatoreAI.java` (72) — le decisioni dell'AI

Il resto (Swing, Properties, immagini) è codice che si spiega guardandolo. 5 giorni a 2-3 ore sono abbondanti: il rischio non è il tempo, è **studiarlo come se fosse di qualcun altro**, cioè leggere passivamente. Il piano sotto è costruito per evitarlo.

### La regola d'oro
Ogni giorno, alla fine, **chiudi il laptop e racconta a voce** quello che hai studiato, come se il prof fosse davanti a te. Se ti blocchi, quello è il punto da rivedere — non rileggere tutto. Se non riesci a dirlo senza il codice sotto gli occhi, non lo sai ancora.

---

## 1. Come funziona la Briscola, spiegata super semplice

Prima di entrare nel codice, il gioco vero. Se questa parte non è salda, tutto il resto (Carta, Tavolo, Partita) resta astratto e non si fissa in testa. Dieci minuti, letta una volta, bastano.

### Le carte

Il mazzo ha **40 carte**, in **4 semi** (bastoni, coppe, denari, spade), da **1 a 10** ciascuno. Non ci sono figure con nomi diversi: il 10 fa da Re, il 9 da Cavallo, l'8 da Fante, e l'Asso è il valore 1.

Ogni carta ha **due "pesi" diversi**, ed è il punto che confonde di più all'inizio:

- **quanto vale in punti** — quello che conta per vincere la partita;
- **quanto è forte** — quello che conta per vincere una singola mano.

| Carta | Punti | Forza (ordine di chi vince) |
|---|---|---|
| Asso (1) | 11 | 1° (la più forte) |
| Tre (3) | 10 | 2° |
| Re (10) | 4 | 3° |
| Cavallo (9) | 3 | 4° |
| Fante (8) | 2 | 5° |
| 7, 6, 5, 4, 2 | 0 | dal 6° al 10° (in quest'ordine) |

Nota la cosa contro-intuitiva: **il Tre vale più punti del Re, ma è più debole dell'Asso**. Punti e forza sono due classifiche diverse sulle stesse carte — è per questo che nel codice ci sono due metodi separati, e lo rivedi nel Giorno 1.

I punti di tutte le carte insieme fanno **120** (4 semi × 30 punti a seme). Vincere significa arrivare a più di 60.

### Come si gioca una mano (una "presa")

A ogni giro, in ordine, ogni giocatore mette **una carta** sul tavolo. Quando tutti hanno giocato, si guarda chi ha vinto quella mano ("presa") con questa regola, in ordine di priorità:

1. **C'è la briscola?** All'inizio della partita si scopre una carta a caso, e il suo seme è la **briscola** per tutta la partita. Chi gioca una carta di briscola batte chiunque non l'abbia giocata, **anche se la sua carta vale meno punti o è più debole** — anche un 2 di briscola batte l'Asso di un altro seme.
2. **Nessuno ha giocato briscola, o l'hanno giocata in più di uno?** Vince chi ha giocato la carta **più forte** fra quelle dello stesso seme che ha aperto il giro.
3. **Chi ha giocato un seme diverso da quello di apertura, senza briscolare, non vince mai** — anche se ha messo un Asso. Deve seguire il seme o briscolare, altrimenti la sua carta non conta per vincere la mano (a differenza di altri giochi di carte, non c'è obbligo di seguire il seme: puoi scartare quello che vuoi, semplicemente non vinci con quello).

Chi vince prende tutte le carte giocate in quel giro e le mette da parte (serviranno per contare i punti a fine partita). Poi **pesca una carta nuova dal mazzo** — chi ha vinto pesca per primo — e apre il giro successivo.

### Come finisce

Si va avanti finché il mazzo non finisce e tutti restano senza carte in mano. A quel punto ognuno conta i punti delle carte che ha vinto nelle sue prese, e **chi ne ha di più vince** (a 61 punti hai già la certezza matematica di aver vinto, ma il conteggio si fa comunque a fine mazzo). A 60 pari è pareggio.

### La versione a squadre che hai implementato

Nella Briscola classica si gioca in 2, ma con 4 giocatori si gioca **2 contro 2**, a squadre fisse, con i compagni seduti **uno di fronte all'altro** (mai vicini, altrimenti sarebbe troppo facile capirsi con gli sguardi). I punti delle carte vinte dai due compagni si sommano insieme, ed è la squadra col totale più alto a vincere. È esattamente questo che fa la classe `Squadra` nel codice: mette insieme le carte vinte da due giocatori e ne somma i punti.

### Il riassunto in una frase

Briscola batte tutto; a parità di seme vince la carta più forte; chi cambia seme senza briscolare non vince mai; a fine partita si contano i punti, non le prese vinte. Se sai spiegare questa frase con un esempio in mano, sai la Briscola — e da qui in poi il codice è solo la traduzione di queste quattro regole in Java.

---

## 2. Il piano dei 5 giorni

| Giorno | Tema | File | Righe |
|---|---|---|---|
| 1 | Il dominio e le regole della Briscola | Seme, Carta, Mazzo, Giocatore, GiocatoreUmano, Squadra, Tavolo | 364 |
| 2 | Il motore della partita e l'AI | Partita, GiocatoreAI, Evento | 252 |
| 3 | Architettura: Observer + Controller *(+ §4 dedicata)* | Observer, Observable, GameController, AudioManager | 223 |
| 4 | View Swing, persistenza, censimento Stream | JBriscola, ProfiloPanel, GiocoPanel, CartaPanel, Immagini, Profilo, GestoreProfili | 817 |
| 5 | Simulazione d'orale e domande scomode | tutto | — |

L'ordine non è casuale: si va **dal basso verso l'alto**. Prima gli oggetti che rappresentano le cose (carta, mazzo), poi chi le fa muovere (partita), poi come lo si comunica alla grafica (observer, controller), poi la grafica. Se studi la GUI per prima non capisci cosa sta disegnando.

---

### GIORNO 1 — Il dominio e le regole

**Cosa leggi**: [Seme.java](Jbriscola/src/jbriscola/model/Seme.java), [Carta.java](Jbriscola/src/jbriscola/model/Carta.java), [Mazzo.java](Jbriscola/src/jbriscola/model/Mazzo.java), [Giocatore.java](Jbriscola/src/jbriscola/model/Giocatore.java), [GiocatoreUmano.java](Jbriscola/src/jbriscola/model/GiocatoreUmano.java), [Squadra.java](Jbriscola/src/jbriscola/model/Squadra.java), [Tavolo.java](Jbriscola/src/jbriscola/model/Tavolo.java)

**Le 5 cose che devi saper dire a voce:**

1. **Perché `getPunti()` e `getForza()` sono due metodi separati** ([Carta.java:37](Jbriscola/src/jbriscola/model/Carta.java#L37) e [:53](Jbriscola/src/jbriscola/model/Carta.java#L53)). È la domanda più probabile su questa classe, e la risposta è pulitissima: il Tre vale **10 punti** ma è **più debole** dell'Asso. Punti e forza sono due ordinamenti diversi sulle stesse carte, quindi due metodi. Se avessi usato un solo numero il gioco sarebbe sbagliato.

2. **Perché la somma dei punti fa 120**. 4 semi × (11 + 10 + 4 + 3 + 2) = 4 × 30 = 120. Serve per dire che a 61 hai vinto, e a 60-60 è pareggio. Questo numero l'ho usato come verifica: se il mazzo non somma 120, ho sbagliato qualcosa.

3. **La regola di chi batte chi** ([Tavolo.java:91](Jbriscola/src/jbriscola/model/Tavolo.java#L91)). Tre casi, in quest'ordine:
   - una è briscola e l'altra no → vince la briscola;
   - stesso seme → vince la forza maggiore;
   - semi diversi e nessuna briscola → **la sfidante non vince mai** (chi cambia seme senza briscolare non può prendere).

   E poi il metodo `vincitore()` ([Tavolo.java:76](Jbriscola/src/jbriscola/model/Tavolo.java#L76)) scorre le 4 giocate tenendo "la migliore finora" e la sfida con la successiva. Nota che così il **seme di apertura non serve esplicitamente** nel confronto: è implicito, perché la prima carta è la migliore di partenza e chi non la segue né briscola non la batte mai.

4. **Perché `Giocatore` è astratta**. Nome, mano e carte vinte sono identici per umano e AI: quella roba sta in comune. Cambia solo *come si sceglie la carta*, quindi `scegliCarta` è astratto. È polimorfismo: `Partita` lavora su `Giocatore`, non sa se dietro c'è un umano o un bot.

5. **Perché `Giocata` è una classe interna a `Tavolo`** ([Tavolo.java:13](Jbriscola/src/jbriscola/model/Tavolo.java#L13)). Sul tavolo non basta sapere *quali* carte ci sono, serve sapere *chi* le ha messe, altrimenti a fine presa non so a chi dare le carte. `Giocata` accoppia le due cose. È interna perché fuori dal tavolo non ha senso, non è un concetto autonomo del gioco.

**Prova del nove (fallo davvero, su carta):** disegna 4 carte + un seme di briscola e dì chi prende, senza guardare il codice. Ripeti con questi casi, che sono quelli che il prof può proporre:
- tutte e 4 dello stesso seme, nessuna briscola;
- due briscole in mezzo alle altre;
- nessuno segue il seme di apertura e nessuno briscola (→ vince chi ha aperto);
- l'ultimo gioca una briscola bassa contro un Asso di un altro seme (→ vince la briscola bassa).

---

### GIORNO 2 — Il motore della partita e l'AI

**Cosa leggi**: [Partita.java](Jbriscola/src/jbriscola/model/Partita.java), [GiocatoreAI.java](Jbriscola/src/jbriscola/model/GiocatoreAI.java), [Evento.java](Jbriscola/src/jbriscola/model/Evento.java)

**Le 5 cose che devi saper dire a voce:**

1. **Cosa fa `inizia()`** ([Partita.java:47](Jbriscola/src/jbriscola/model/Partita.java#L47)): mescola, pesca la carta di briscola e la tiene da parte, distribuisce 3 carte a testa (il ciclo esterno è sulle 3 carte e quello interno sui giocatori, cioè si distribuisce "a giro" come nella realtà), mette il turno a 0 e notifica `PARTITA_INIZIATA`.

2. **Come sono fatte le squadre** ([Partita.java:37](Jbriscola/src/jbriscola/model/Partita.java#L37)). L'ordine al tavolo è `[umano, Avversario 1, Compagno, Avversario 2]`. Le squadre sono i posti **0 e 2** contro **1 e 3**, cioè i compagni seduti di fronte, come nella Briscola vera in cui non si gioca mai contro il proprio vicino. Quindi "Noi" = umano + Compagno, "Loro" = i due avversari. Questa è la ragione per cui il compagno è il *secondo* bot della lista e non il primo.

3. **Il ciclo dei turni**, e il dettaglio che il prof può cercare: in `giocaCarta()` ([Partita.java:71](Jbriscola/src/jbriscola/model/Partita.java#L71)) il turno avanza con `(turno + 1) % 4`, **ma solo se il tavolo non è ancora pieno**. Se è la quarta carta il turno resta fermo: la partita si "congela" e aspetta che sia il controller a chiamare `chiudiPresa()`. È voluto — serve a lasciare le 4 carte a video un attimo prima di raccoglierle. È il punto in cui il model e il tempo dell'interfaccia si incontrano.

4. **Cosa fa `chiudiPresa()`** ([Partita.java:93](Jbriscola/src/jbriscola/model/Partita.java#L93)), in ordine: calcola il vincitore, gli assegna le 4 carte, pulisce il tavolo, notifica, **imposta il vincitore come primo di mano e come turno corrente**, fa pescare tutti, e se nessuno ha più carte notifica `PARTITA_FINITA`.

5. **Il conto della pesca** ([Partita.java:111](Jbriscola/src/jbriscola/model/Partita.java#L111)) — questa è una bella cosa da raccontare perché mostra che hai verificato i numeri, non solo scritto codice:

   40 carte totali − 1 di briscola messa da parte − 12 distribuite = **27 nel mazzo**. Ogni presa tutti pescano 1, quindi 4 per giro: 27 ÷ 4 = 6 giri pieni (24 carte), **restano 3**. Al settimo giro pescano in tre dal mazzo e **il quarto prende la carta di briscola scoperta** — che infatti nella Briscola è sempre l'ultima a uscire, e la prende chi pesca per ultimo. Da lì il mazzo è finito e le tre prese restanti si giocano con le carte in mano. **10 prese in tutto**, i conti tornano esatti.

   Nota anche che si pesca **partendo dal vincitore** della presa, non da posizione 0: è la regola vera, chi ha preso pesca per primo.

6. **L'AI in due regole** ([GiocatoreAI.java:19](Jbriscola/src/jbriscola/model/GiocatoreAI.java#L19)):
   - se apre il giro (tavolo vuoto): gioca la carta che vale **meno punti**, cioè non spreca i carichi quando non sa cosa succederà;
   - se risponde: calcola i punti già sul tavolo, cerca fra le sue carte la **più economica con cui vincerebbe** e la gioca **solo se sul tavolo c'è qualcosa da prendere** (`puntiSulTavolo > 0`). Altrimenti scarta la più bassa.

   La condizione sui punti è la parte "intelligente": prendere una presa da 0 punti spendendo un Asso è una perdita netta, quindi non lo fa. Sii onesto sui **limiti**: non guarda le carte già uscite, non conta le briscole rimaste, e soprattutto **non sa che ha un compagno** — se il compagno sta già vincendo la presa, l'AI cerca di superarlo lo stesso. Questo lo sai ed è una scelta di scope, non una svista (vedi §7, "cosa miglioreresti").

**Prova del nove:** su un foglio, disegna la sequenza temporale di **una presa completa**, dal click dell'umano fino a quando i quattro hanno di nuovo 3 carte in mano. Deve venirti senza guardare. Poi rispondi a voce: *"quante prese si giocano in una partita e perché esattamente quel numero?"*

---

### GIORNO 3 — Architettura: Observer e Controller

Questa è la giornata che **pesa di più sul voto**: MVC e Observer non sono un extra, sono scritti nella consegna come specifica obbligatoria ("NON IMPLEMENTARE MVC e/o Observer Observable non è considerata una scelta appropriata").

**Cosa leggi**: [Observer.java](Jbriscola/src/jbriscola/observer/Observer.java), [Observable.java](Jbriscola/src/jbriscola/observer/Observable.java), [GameController.java](Jbriscola/src/jbriscola/controller/GameController.java), [AudioManager.java](Jbriscola/src/jbriscola/controller/AudioManager.java)

> **Questa giornata ha una sezione dedicata: la §4.** Le 6 cose qui sotto sono lo scheletro; le risposte pronte per l'orale, le domande di rimbalzo e cosa puoi ammettere stanno lì.

**Le 6 cose che devi saper dire a voce:**

1. **Chi è cosa.** `Partita extends Observable` → è l'osservato. `GiocoPanel implements Observer` → è l'osservatore. Il controller li mette in contatto con `partita.addObserver(view)` ([GameController.java:49](Jbriscola/src/jbriscola/controller/GameController.java#L49)). Il model **non ha nessun import di Swing e nessun riferimento alla view**: questo è il punto, e puoi farlo verificare aprendo gli import di `Partita.java`.

2. **Perché Observable te la sei scritta** ([Observable.java](Jbriscola/src/jbriscola/observer/Observable.java), 29 righe). Perché `java.util.Observable` è **deprecata da Java 9**: non è type-safe, non è serializzabile in modo utile e non garantisce l'ordine delle notifiche. Riscriverla è 29 righe e la controlli tu.

3. **Il dettaglio della copia difensiva** ([Observable.java:24](Jbriscola/src/jbriscola/observer/Observable.java#L24)): itero su `new ArrayList<>(observers)` e non sulla lista vera, perché se un observer si rimuovesse durante l'`update` avrei una `ConcurrentModificationException`. È il tipo di dettaglio che dimostra che il codice l'hai ragionato tu.

4. **Cosa viaggia nella notifica.** Un valore dell'enum `Evento` (5 valori). Un enum e non una stringa perché il compilatore controlla i nomi e nello `switch`/confronto non puoi sbagliare a scrivere. La notifica dice **cosa è successo**, non *cosa disegnare*: è la view a decidere come reagire, e infatti oggi reagisce quasi sempre allo stesso modo (ridisegna tutto) tranne per `PARTITA_FINITA`, dove mostra anche il dialogo dell'esito.

5. **Come si concatena il flusso: `prosegui()`** ([GameController.java:77](Jbriscola/src/jbriscola/controller/GameController.java#L77)). È il metodo centrale del controller ed è **ricorsivo attraverso i Timer**. Ad ogni chiamata guarda lo stato della partita e sceglie una fra quattro strade:
   - tavolo pieno → aspetta 1200 ms, chiude la presa, suona, e **richiama `prosegui()`**;
   - partita finita → `finePartita()`;
   - tocca all'umano → **non fa niente e ritorna** (il flusso riparte dal click, `giocaUmano`);
   - tocca a un'AI → aspetta 800 ms, le fa scegliere la carta, la gioca, e **richiama `prosegui()`**.

   Dillo così: *"il flusso non è un ciclo while, è una catena di richiami. Si ferma da sola quando tocca all'umano, e riparte quando clicca."* Se ci fosse un `while` la GUI si bloccherebbe.

6. **Perché `javax.swing.Timer` e non un `Thread`.** Il Timer di Swing esegue il suo `ActionListener` **sull'Event Dispatch Thread**, lo stesso thread su cui Swing disegna. Con un `Thread` normale (o `Thread.sleep`) avrei toccato lo stato del gioco da un thread diverso mentre Swing disegna, che è il classico modo di ottenere sfarfallii e blocchi. Il Timer mi dà il ritardo senza uscire dall'EDT. E `setRepeats(false)` perché voglio uno sparo solo, non un timer periodico.

**Prova del nove:** disegna lo schema a tre blocchi Model / View / Controller con le frecce, e giustifica **ogni freccia e ogni freccia mancante**. In particolare devi saper spiegare perché la freccia Model → View non è una dipendenza diretta ma passa dall'interfaccia `Observer`.

---

### GIORNO 4 — View Swing, persistenza, Stream

**Cosa leggi**: [JBriscola.java](Jbriscola/src/jbriscola/view/JBriscola.java), [GiocoPanel.java](Jbriscola/src/jbriscola/view/GiocoPanel.java), [CartaPanel.java](Jbriscola/src/jbriscola/view/CartaPanel.java), [Immagini.java](Jbriscola/src/jbriscola/view/Immagini.java), [ProfiloPanel.java](Jbriscola/src/jbriscola/view/ProfiloPanel.java), [Profilo.java](Jbriscola/src/jbriscola/model/Profilo.java), [GestoreProfili.java](Jbriscola/src/jbriscola/model/GestoreProfili.java)

**Le 6 cose che devi saper dire a voce:**

1. **`CardLayout` per cambiare schermata** ([JBriscola.java:26](Jbriscola/src/jbriscola/view/JBriscola.java#L26)). Due "carte" nel frame, `profilo` e `gioco`, e `layout.show(...)` per passare dall'una all'altra. Alternativa scartata: aprire una seconda `JFrame` — brutto e più difficile da gestire.

2. **I layout manager che hai usato e perché** (domanda classica):
   - `BorderLayout` in `GiocoPanel`: NORTH = briscola e punteggio, CENTER = tavolo, SOUTH = la tua mano. Le tre zone naturali di un tavolo da gioco.
   - `FlowLayout` per le file di carte: si allineano in riga e vanno a capo da sole.
   - `BoxLayout` verticale in `ProfiloPanel`. **Con un motivo vero**: c'era prima un `GridLayout` e le righe a altezza fissa **tagliavano l'avatar**. È scritto anche nel commento a [ProfiloPanel.java:49](Jbriscola/src/jbriscola/view/ProfiloPanel.java#L49). Un aneddoto così vale più di dieci definizioni da manuale.

3. **Come funziona un'animazione** ([CartaPanel.java:33](Jbriscola/src/jbriscola/view/CartaPanel.java#L33)). Il concetto in una frase: *un'animazione è un valore che cambio un pochino a ogni tick di un Timer, seguito da `repaint()`*. Qui i valori sono due, `alpha` (0 → 1, la dissolvenza) e `scala` (0.5 → 1, l'ingrandimento), il tick è ogni 25 ms, e quando arrivano entrambi a 1 il timer si ferma.

   In `paintComponent` ([CartaPanel.java:67](Jbriscola/src/jbriscola/view/CartaPanel.java#L67)): l'`alpha` diventa un `AlphaComposite`, la `scala` una `Graphics2D.scale`. Sappi spiegare il **triplo translate**: `scale` ingrandisce rispetto all'origine (angolo alto-sinistra), quindi la carta "scapperebbe" in basso a destra. Sposto l'origine al centro, scalo, e la rimetto dov'era — così cresce restando ferma al centro.

4. **La cache delle immagini** ([Immagini.java:26](Jbriscola/src/jbriscola/view/Immagini.java#L26)). Una `HashMap` statica nome → `ImageIcon`. Senza, rileggerei e riscalerei lo stesso PNG da disco a ogni `repaint()`, che è decine di volte al secondo. Metto in cache **anche il null**, così un file mancante non lo ricerco all'infinito.

5. **La persistenza con `Properties`** ([GestoreProfili.java](Jbriscola/src/jbriscola/model/GestoreProfili.java)). Formato chiave=valore, classe standard di Java, zero codice di parsing e zero dipendenze. Lo schema: una chiave `nicknames` con l'elenco separato da virgole, e per ogni nick quattro chiavi `nick.avatar`, `nick.giocate`, `nick.vinte`, `nick.perse`. Quando si salva: alla creazione di un profilo e a fine partita.

   **Perché non la serializzazione Java**: il file diventa binario, illeggibile, e si rompe se cambio la classe. **Perché non JSON**: servirebbe una libreria esterna, e la consegna non la chiede.

6. **Il censimento completo degli Stream** — vedi la §5, imparalo lì.

**Prova del nove:** a memoria, elenca i punti in cui usi gli Stream e cosa fa ciascuno. Poi: apri `GiocoPanel.aggiornaTutto()` e spiega perché ridisegna **tutto** invece di aggiornare solo la carta cambiata (risposta: con 4 carte sul tavolo e 3 in mano il costo è nullo, e il codice resta molto più semplice — è una scelta di proporzione, non pigrizia).

---

### GIORNO 5 — Simulazione d'orale

Niente lettura nuova. Solo questo, in quest'ordine:

1. **Racconta il progetto per 10 minuti a voce**, senza appunti, seguendo la traccia della §3 (il flusso della partita). Registrati col telefono e riascoltati: senti subito dove esiti.
2. **Le domande scomode** (§7). Sono quelle in cui il prof preme su un punto debole del codice. Preparale una per una: la risposta giusta non è difendersi, è **riconoscere il limite e dire come lo sistemeresti**.
3. **Rileggi la relazione consegnata** ([Relazione-JBriscola.md](Relazione-JBriscola.md)) e il **diagramma delle classi**. Il prof ha davanti quelli: ogni cosa che hai scritto lì può diventare una domanda. Controlla la §8, dove segnalo i punti in cui la relazione e il codice non combaciano al 100%.
4. **Sappi dire 3 cose che miglioreresti.** È quasi sempre l'ultima domanda e chiuderla bene vale molto. Le trovi in §7.
5. **Fai partire il gioco e giocaci due partite di fila.** Devi conoscere il comportamento reale, non solo il codice — se il prof ti chiede "cosa succede se X" la risposta migliore è "l'ho provato, succede Y".

---

## 3. Il flusso di una partita, in 12 passi

Questa è la spina dorsale del tuo racconto all'orale. Imparala e tutto il resto ci si appende sopra.

1. `main` in [JBriscola.java:50](Jbriscola/src/jbriscola/view/JBriscola.java#L50) apre la finestra dentro `SwingUtilities.invokeLater` (la GUI si costruisce sull'EDT, non sul thread `main`).
2. Il costruttore crea il `GestoreProfili`, che **legge subito `profili.properties`** e ricarica i profili salvati.
3. `mostraMenu()` mette a video `ProfiloPanel`: elenco profili, avatar, statistiche, creazione nuovo profilo.
4. Click su "Gioca" → `ProfiloPanel` chiama la callback `Avvio.avviaPartita(profilo)`, che è `JBriscola::iniziaGioco`.
5. `iniziaGioco` crea il `GameController` (gli passa il profilo scelto e il gestore) e il `GiocoPanel`, e passa alla carta "gioco".
6. `gioco.avvia()` → `controller.nuovaPartita(this)`: il controller crea l'umano e i 3 bot, crea la `Partita`, **registra il GiocoPanel come observer**, chiama `partita.inizia()`.
7. `inizia()` mescola, scopre la briscola, dà 3 carte a testa, notifica `PARTITA_INIZIATA` → la view si ridisegna la prima volta.
8. `prosegui()` guarda di chi è il turno. Turno 0 è l'umano, quindi **non fa niente e aspetta**.
9. L'utente clicca una carta → `MouseListener` → `controller.giocaUmano(c)` → controlli (è il tuo turno? la carta è in mano?) → `partita.giocaCarta(c)` → notifica `CARTA_GIOCATA` → la view ridisegna → suono → `prosegui()`.
10. Ora tocca alle AI: `prosegui()` fa partire un Timer da 800 ms, l'AI sceglie, gioca, notifica, e `prosegui()` si richiama. Tre volte.
11. Tavolo pieno → Timer da 1200 ms (le 4 carte restano a video) → `chiudiPresa()`: vincitore, carte assegnate, tavolo pulito, tutti pescano, il vincitore apre il prossimo giro → `prosegui()`. **Si torna al punto 8.**
12. Dopo 10 prese le mani sono vuote → `PARTITA_FINITA` → `finePartita()` confronta i punti delle squadre, aggiorna il profilo (`registraVittoria` / `registraSconfitta`), **salva su file**, e la view mostra l'esito e torna al menu.

---

## 4. L'Observer: la sezione da sapere a memoria

Dopo l'MVC è la domanda più probabile dell'orale, perché la consegna la mette nero su bianco come requisito: *"NON IMPLEMENTARE MVC e/o ObserverObservable non è considerata una scelta appropriata, l'adozione è richiesta come SPECIFICA DI PROGETTO"*. Non è un extra che hai aggiunto: è un pezzo di consegna, e va difeso come tale.

### 4.1 Attenzione: sono due domande diverse

L'errore da non fare è fonderle in una. Se rispondi alla prima con la risposta della seconda, sembri uno che non sa perché ha fatto le cose:

| Domanda | Tipo | Risposta corretta |
|---|---|---|
| *Perché hai usato il pattern Observer?* | architettura | risolve un problema concreto del gioco → §4.2 |
| *Perché ti sei scritto la tua `Observable` invece di usare quella di Java?* | implementazione | quella di Java è deprecata → §4.4 |

**La specifica non ti chiedeva la classe `java.util.Observable`, ti chiedeva il pattern.** Quindi "volevo rimpiazzare la versione deprecata di Java" non è una risposta alla prima domanda: farebbe sembrare che il pattern ti sia capitato addosso mentre sostituivi una classe.

### 4.2 Perché hai usato il pattern — parti dal problema, non dalla definizione

Non attaccare con "l'Observer è un pattern comportamentale in cui un soggetto mantiene una lista di dipendenti". Quella è la definizione da manuale e chiunque può averla letta. Attacca dal problema che avevi:

> In JBriscola lo stato del gioco cambia in momenti che l'interfaccia non può prevedere. Io clicco una carta, ma poi giocano tre AI a 800 ms l'una dall'altra, la presa si chiude dopo un secondo e mezzo, tutti pescano una carta nuova. La view deve aggiornarsi a ognuno di questi momenti, ma non è lei a deciderli.
>
> Le strade erano due. O la `Partita` chiama direttamente il `GiocoPanel` per farlo ridisegnare — e allora il model deve tenersi un riferimento alla view e importare Swing, cioè la logica del gioco non esisterebbe più senza la grafica. Oppure la view controlla di continuo se è cambiato qualcosa, che è spreco e comunque non le direbbe *cosa* è cambiato.
>
> Con l'Observer la partita si limita ad annunciare che è successo qualcosa e cosa, e chi si è registrato reagisce. Il model non sa chi lo sta ascoltando: sa solo che esiste un'interfaccia `Observer` con un metodo `update`.

Poi chiudi collegandolo all'altra specifica obbligatoria, perché sono la stessa cosa vista da due lati: **l'Observer è ciò che rende vera la separazione richiesta dall'MVC.** Senza, `model` e `view` sarebbero solo due cartelle diverse con dentro codice comunque accoppiato.

### 4.3 La prova da fargli vedere dal vivo

Questa è la mossa migliore della sezione, perché smette di essere una tua affermazione e diventa un fatto che lui verifica in tre secondi.

Apri [Partita.java](Jbriscola/src/jbriscola/model/Partita.java) e mostragli gli import. Sono tre in tutto:

```java
import java.util.ArrayList;
import java.util.List;
import jbriscola.observer.Observable;
```

Poi invitalo a controllare tutto il package: **nel `model` non c'è un solo import di `javax.swing` o `java.awt`, e nessuna classe del model conosce `view` o `controller`.** Verificato, è pulito al 100%. È la dimostrazione che il disaccoppiamento è reale e non decorativo.

Se vuole vedere il verso opposto, i cinque punti in cui la partita notifica:

| Riga | Evento | Quando |
|---|---|---|
| [60](Jbriscola/src/jbriscola/model/Partita.java#L60) | `PARTITA_INIZIATA` | fine di `inizia()`, carte distribuite |
| [76](Jbriscola/src/jbriscola/model/Partita.java#L76) | `CARTA_GIOCATA` | dentro `giocaCarta()` |
| [97](Jbriscola/src/jbriscola/model/Partita.java#L97) | `PRESA_CHIUSA` | dentro `chiudiPresa()`, dopo l'assegnazione |
| [107](Jbriscola/src/jbriscola/model/Partita.java#L107) | `PARTITA_FINITA` | se nessuno ha più carte |
| [126](Jbriscola/src/jbriscola/model/Partita.java#L126) | `CARTE_PESCATE` | fine di `pesca()` |

### 4.4 Perché non `java.util.Observable`

Qui "è deprecata" va benissimo, ma devi sapere **perché**, altrimenti la domanda successiva ti prende in contropiede. È deprecata **da Java 9**, e la documentazione ufficiale dà tre motivi:

1. il modello di eventi è troppo limitato;
2. **l'ordine delle notifiche non è specificato**;
3. i cambiamenti di stato non corrispondono uno-a-uno alle notifiche.

Il dettaglio più concreto da citare, se vuoi fare colpo: quella di Java ti obbliga a chiamare `setChanged()` **prima** di `notifyObservers()`, e se te lo dimentichi non parte niente e **non ricevi nessun errore**. È una trappola classica. Nella tua versione `notifyObservers` avvisa e basta.

C'è poi un motivo strutturale: `java.util.Observable` è una **classe**, non un'interfaccia, quindi occuparla ti brucia l'unica ereditarietà disponibile. (Onestà: vale anche per la tua, dato che `Partita extends Observable`. La differenza è che la tua la controlli tu e potresti trasformarla in un'interfaccia con metodi di default quando ti serve.)

E il vantaggio pratico che hai ottenuto: la tua è **29 righe**, la leggi tutta in un minuto, e passi un valore tipizzato dell'enum `Evento` invece di un `Object` generico.

### 4.5 Il dettaglio che ti fa fare bella figura

[Observable.java:24](Jbriscola/src/jbriscola/observer/Observable.java#L24) — la copia difensiva:

```java
protected void notifyObservers(Object arg) {
    //copia per evitare problemi se un observer si rimuove durante l'update
    for (Observer o : new ArrayList<>(observers))
        o.update(this, arg);
}
```

Itero su una copia e non sulla lista vera: se un observer si rimuovesse durante l'`update`, iterando sull'originale avrei una `ConcurrentModificationException`. Sono due righe che dimostrano di aver pensato al pattern e non solo di averlo copiato.

**Sappi però collocarlo con onestà se ti ci porta**: è una preoccupazione più matura del resto del progetto, dove altrove duplichi un metodo di dieci righe. La risposta vera è che è il problema classico dell'Observer, sta su qualunque spiegazione seria del pattern, e ti sei fidato del consiglio pur non avendo ancora la stessa maturità sul resto. Le competenze si acquisiscono a macchie, soprattutto quando impari un pattern mentre lo applichi.

### 4.6 Le domande di rimbalzo (preparale, arrivano dopo la prima risposta)

**«E se ci fossero due view?»**
Chiamo `addObserver` due volte e `Partita` non cambia di una riga. È esattamente il vantaggio del pattern: il numero di osservatori è un dettaglio che il model ignora. Oggi l'observer è uno solo, `GiocoPanel`, registrato dal controller in [GameController.java:49](Jbriscola/src/jbriscola/controller/GameController.java#L49).

**«Perché passi un enum e non una stringa?»**
Perché il compilatore controlla i nomi: con una stringa un errore di battitura passa la compilazione e si scopre a runtime. E l'enum mi dà l'elenco chiuso di cosa può succedere, che è documentazione gratis.

**«Chi rimuove l'observer a fine partita?»**
Nessuno — `removeObserver` è definito in `Observable` ma **non lo chiamo mai** in tutto il progetto. Non causa un leak perché a ogni partita il controller crea una `Partita` nuova e la finestra crea un `GiocoPanel` nuovo, quindi i vecchi vengono buttati via insieme alla loro lista di osservatori. Ma è un metodo che sta lì inutilizzato, e in un'applicazione con oggetti a vita lunga la mancata deregistrazione è proprio il modo classico di tenere in vita oggetti morti. Sapilo prima che te lo chieda.

**«Notifichi `CARTE_PESCATE`, ma la view fa la stessa cosa per tutti gli eventi. Non è ridondante?»**
Sì, nell'uso attuale lo è: `GiocoPanel.update` ridisegna tutto e distingue solo `PARTITA_FINITA` per mostrare il dialogo. Gli eventi separati servono a dire *cosa* è successo, non *cosa disegnare*, e la granularità c'è perché una view diversa (o un pannello di log, o un'animazione della pescata) potrebbe distinguerli senza toccare il model. Ridisegnare tutto è una scelta di proporzione: con 4 carte sul tavolo e 3 in mano il costo è nullo.

**«Da quale thread arriva la notifica?»**
Vedi §7, domanda D6 — è la stessa domanda e la risposta ti fa fare bella figura.

### 4.7 Cosa puoi ammettere e cosa no

C'è una differenza enorme fra ammettere un **percorso di apprendimento** e ammettere di **non capire adesso**. Il primo ti rafforza, il secondo ti affonda — e su una specifica obbligatoria ti fa scavare addosso per venti minuti.

- ✅ *"L'ho studiato mentre lo applicavo, all'inizio non mi era chiaro perché il model non potesse chiamare direttamente la view"*
- ✅ *"La cosa che mi ha richiesto più tempo è stata capire da quale thread arrivano le notifiche"* — ed è vero, è scritto anche nella relazione
- ✅ *"Ho scelto di riscrivermela perché quella di Java è deprecata e volevo capire cosa c'era dentro"*
- ❌ *"Non l'ho capito a pieno"*
- ❌ *"Cercavo solo di rimpiazzare la versione deprecata"* — risponde alla domanda sbagliata (§4.1)

---

## 5. Censimento degli Stream (11 usi)

La consegna chiede *"utilizzo appropriato di Stream\<T\>"*, ed è un punto su cui il prof insiste sempre. Sappili elencare a memoria.

| # | Dove | Cosa fa | Operazioni |
|---|---|---|---|
| 1 | `Squadra.getPunti` | somma i punti delle carte vinte dai due compagni | `flatMap` → `mapToInt` → `sum` |
| 2 | `Tavolo.getCarte` | dalle giocate estrae solo le carte | `map` → `collect` |
| 3 | `Tavolo.raccogliCarte` | idem, per darle al vincitore | `map` → `collect` |
| 4 | `GiocatoreAI.scegliCarta` | punti già presenti sul tavolo | `mapToInt` → `sum` |
| 5 | `GiocatoreAI.scegliCarta` | la carta più economica con cui vincerei | `filter` → `min` → `orElse` |
| 6 | `GiocatoreAI.cartaPiuBassa` | la carta che vale meno in mano | `min` con comparatore a due livelli |
| 7 | `Partita.chiudiPresa` | nessuno ha più carte? | `noneMatch` |
| 8 | `Partita.isFinita` | idem | `noneMatch` |
| 9 | `GestoreProfili.trova` | cerca il profilo per nickname | `filter` → `findFirst` → `orElse` |
| 10 | `GestoreProfili.salva` | lista dei nickname da scrivere su file | `map` → `toList` |
| 11 | `Immagini.avatarDisponibili` | file avatar della cartella, ordinati | `Stream.of` → `map` → `sorted` → `collect` |

**Il più interessante da far vedere è il #1**, `Squadra.getPunti`, perché è l'unico con `flatMap`: parto da 2 giocatori, ognuno ha una lista di carte vinte, e `flatMap` **appiattisce due liste in un unico flusso di carte** che poi sommo. Sappi spiegare la differenza `map` / `flatMap`: `map` trasforma un elemento in un elemento (avrei ottenuto uno stream di *liste*), `flatMap` trasforma un elemento in uno stream e li concatena.

**Il #6 è il secondo da mostrare** perché ha un comparatore composto: `comparingInt(Carta::getPunti).thenComparingInt(Carta::getForza)`. A parità di punti (e ci sono tante carte da 0 punti) sceglie la meno forte. Senza il `thenComparing` scarterei a caso fra le carte lisce.

**Cose da sapere sugli Stream in generale**, perché la domanda di teoria arriva:
- **intermedie vs terminali**: `filter`, `map`, `flatMap`, `sorted` sono intermedie e sono *lazy* (non fanno niente finché non arriva una terminale); `sum`, `collect`, `min`, `findFirst`, `noneMatch`, `toList` sono terminali e fanno partire il calcolo. Uno stream si consuma una volta sola.
- **`min` e `findFirst` restituiscono `Optional`**, ed è per questo che nel codice trovi sempre `.orElse(...)` dietro: è il modo di gestire il caso "non c'è niente" senza rischiare un `NullPointerException`.
- **`mapToInt` restituisce un `IntStream`**, non uno `Stream<Integer>`: serve perché `sum()` esiste solo sugli stream primitivi, ed evita l'autoboxing.
- **Trappola**: in `ProfiloPanel.aggiornaElenco` c'è `gestore.getProfili().forEach(...)`, che **non è uno stream** — è `Iterable.forEach`. Non contarlo se ti chiedono l'elenco.
- **Se ti chiedono "gli stream sono sempre meglio dei for?"**: no. Nel `Mazzo` la generazione delle 40 carte è un doppio `for` annidato ed è la scelta giusta: due cicli su indici sono più leggibili di un `flatMap` di range. Gli stream li ho usati dove l'operazione è "filtra / trasforma / riduci una collezione", non dovunque.

---

## 6. I design pattern, e cosa dire di ciascuno

| Pattern | Dove | Perché |
|---|---|---|
| **MVC** | i 4 package | separa dati/logica, presentazione e coordinamento. Il model non importa Swing. |
| **Observer/Observable** | `jbriscola.observer`, `Partita`, `GiocoPanel` | il model avvisa la view senza conoscerla |
| **Singleton** | `AudioManager` | una sola istanza che gestisce l'audio, `getInstance()` |
| **Callback / Strategy leggero** | `ProfiloPanel.Avvio`, il `Runnable tornaAlMenu` | il pannello non conosce la finestra: riceve *cosa fare*, non *chi lo fa* |
| **Cache (Flyweight-ish)** | `Immagini` | riusa le stesse `ImageIcon` invece di ricrearle |

**Attenzione a due punti** dove è facile farsi mettere in difficoltà:

- La relazione dice che `Giocatore` fa *"una cosa simile al template method"*. È scritto bene ("simile"), ma se il prof preme: il **Template Method** vero è un metodo concreto nella classe base che definisce lo scheletro di un algoritmo e chiama passi astratti. Qui non c'è: `Giocatore` ha solo stato condiviso e un metodo astratto. È **ereditarietà + polimorfismo**, che è la cosa onesta da dire. Non fingere che sia Template Method.
- Il **Singleton** di `AudioManager` non è thread-safe (`if (instance == null)` senza sincronizzazione). Sappilo: nel progetto va bene perché lo chiamo solo dall'EDT, cioè da un thread solo. Se te lo chiede, la risposta è "in un contesto multi-thread servirebbe `synchronized` o l'inizializzazione statica; qui c'è un thread solo".

---

## 7. Le domande scomode (e la risposta onesta)

**Questa è la sezione più importante del documento.** Il modo migliore per dimostrare che il codice è tuo non è saper recitare cosa fa: è **conoscerne i difetti**. Chi ha copiato un progetto non sa dove è debole. Chi l'ha scritto sì.

La formula per rispondere è sempre la stessa, tre pezzi: *(1) sì, è così — (2) ecco perché l'ho fatto — (3) ecco come lo sistemerei.*

### D1. «`hashCode()` di `Carta` restituisce solo il valore. Ti sembra corretto?»
Il contratto è **rispettato**: due carte uguali (`equals` → stesso seme e stesso valore) hanno per forza lo stesso hash. Quello che non rispetto è la *qualità*: quattro carte diverse (il 3 dei quattro semi) collidono. È una perdita di prestazioni, non un bug. Nel progetto le carte stanno in `ArrayList`, mai in `HashMap` o `HashSet`, quindi `hashCode` di fatto non viene mai usato. **Come lo sistemerei**: `Objects.hash(seme, valore)`, oppure `seme.ordinal() * 10 + valore`.

### D2. «`GiocatoreUmano.scegliCarta` restituisce `null`. Non è un difetto di progettazione?»
Sì, ed è il punto più discutibile del model. Il metodo astratto presuppone che il giocatore sappia decidere da solo, cosa che per l'umano non è vera: la scelta arriva da fuori (view → controller). **Come lo sistemerei**: togliere `scegliCarta` dalla classe base e metterlo solo su `GiocatoreAI` (`Partita` farebbe un `instanceof` o il controller chiamerebbe direttamente il bot), oppure estrarre una `Strategia` come oggetto separato. Ho tenuto questa forma perché così `Partita` tratta tutti e quattro allo stesso modo, ma il prezzo è quel `null`. Nota che in [GameController.java:108](Jbriscola/src/jbriscola/controller/GameController.java#L108) c'è una rete di sicurezza (`if (scelta == null && g.haCarte())` → gioca la prima carta) proprio perché quel `null` esiste.

### D3. «La logica di chi batte chi è scritta due volte.»
Vero, ed è la duplicazione più fastidiosa del progetto: `Tavolo.batte` ([Tavolo.java:91](Jbriscola/src/jbriscola/model/Tavolo.java#L91)) e `GiocatoreAI.battuta` ([GiocatoreAI.java:60](Jbriscola/src/jbriscola/model/GiocatoreAI.java#L60)) hanno lo stesso identico corpo. È successo perché `Tavolo.batte` è privato e serve dentro il tavolo, mentre all'AI serve confrontare due carte qualsiasi. **Come lo sistemerei**: un metodo statico di utilità — per esempio `Carta.batte(Carta a, Carta b, Seme briscola)` — chiamato da entrambi. Così se cambio la regola la cambio in un posto solo. Attenzione: la relazione dice che l'AI *"riusa la stessa logica"*: in senso concettuale è vero, ma nel codice è copiata, non riusata. Se il prof lo nota, ammettilo subito — è molto peggio negarlo.

### D4. «I getter restituiscono le liste interne. La view può modificare il model?»
Sì, tecnicamente può: `getMano()`, `getCarteVinte()`, `getGiocatori()`, `getGiocate()`, `getProfili()` restituiscono il riferimento alla lista vera, non una copia. È una violazione dell'incapsulamento. Nel progetto non succede nulla perché la view legge soltanto, ma è un invito agli errori. **Come lo sistemerei**: `return Collections.unmodifiableList(mano);` oppure `return new ArrayList<>(mano);` — la prima costa zero e blocca le modifiche a runtime.

### D5. «Perché la partita in pareggio non conta fra quelle giocate?»
Perché `giocate++` sta dentro `registraVittoria()` e `registraSconfitta()` ([Profilo.java:48](Jbriscola/src/jbriscola/model/Profilo.java#L48)), e in caso di 60-60 il controller non chiama nessuno dei due. Quindi `giocate` non è il totale reale, è `vinte + perse`. **Come lo sistemerei**: un `registraPareggio()` che incrementa solo `giocate`, o spostare l'incremento in un metodo `registraPartita()` chiamato sempre. Da sapere prima che te lo chiedano: il pareggio nella Briscola è raro ma possibile, e in un test lo puoi provocare.

### D6. «Da quale thread arriva la notifica alla view? Serve davvero `invokeLater`?»
Domanda cattiva, e la risposta ti fa fare bella figura se la dai completa, perché ha **due parti**.

**Sul thread**: le notifiche arrivano già dall'EDT, perché nascono o da un click del mouse (che Swing consegna sull'EDT) o da un `javax.swing.Timer` (che esegue sull'EDT). Quindi da questo punto di vista l'`invokeLater` in [GiocoPanel.java:74](Jbriscola/src/jbriscola/view/GiocoPanel.java#L74) non è strettamente necessario: è una garanzia a costo zero se un domani spostassi le AI su un thread di calcolo vero.

**Sull'ordine, ed è qui che serve davvero**: `invokeLater` non esegue subito, **mette in coda**. A fine partita questo cambia il comportamento. `mostraEsito()` apre un `JOptionPane` modale, che blocca finché non premi OK, e poi torna al menu ricreando la schermata del profilo. Con `invokeLater` la sequenza è: `chiudiPresa()` notifica e ritorna subito → il controller esegue `finePartita()` che aggiorna e **salva** le statistiche → solo dopo l'EDT mostra il dialogo e torna al menu, con i numeri aggiornati. **Senza** `invokeLater`, il dialogo si aprirebbe dentro `notifyObservers` e il ritorno al menu avverrebbe *prima* che `finePartita()` aggiorni le statistiche: vedresti i numeri della partita precedente.

Quindi: ridondante per la sicurezza sui thread, **determinante per l'ordine delle operazioni**. La spiegazione estesa è in §10 di [Flusso-Progetto.md](Flusso-Progetto.md).

### D7. «Ogni volta che torni al menu crei un nuovo `ProfiloPanel` e lo aggiungi. Cosa succede ai vecchi?»
Restano nel content pane: dopo tre partite ci sono quattro pannelli dentro il frame. **Funziona** — l'ho verificato, `CardLayout.show` mostra l'ultimo aggiunto con quel nome, quindi vedi sempre le statistiche fresche — ma i vecchi non vengono mai rimossi ed è uno spreco. Li ricreo apposta, perché così le statistiche aggiornate compaiono senza dover scrivere codice di refresh. **Come lo sistemerei**: `remove(vecchio)` prima di aggiungere, oppure tenere un solo `ProfiloPanel` e dargli un metodo `aggiorna()` da chiamare al ritorno.

### D8. «C'è una `System.out.println` in mezzo al controller.»
Vero, in [GameController.java:115](Jbriscola/src/jbriscola/controller/GameController.java#L115): stampa in console ogni mossa delle AI. È una stampa di **debug** che ho usato per seguire il flusso dei turni mentre lo sviluppavo (il contatore `mosseGiocate` serve solo a quello). In un progetto finito andrebbe tolta o sostituita con un logger. Non fingere che sia intenzionale-e-basta: dì che ti è servita e che è rimasta.

### D9. «La tua AI è intelligente?»
No, ed è una scelta dichiarata. Sono due regole (apre con la carta meno preziosa; risponde prendendo solo se c'è da prendere e spendendo il minimo). **Non fa** conteggio delle carte uscite, non stima le briscole rimaste e **non tiene conto del compagno** — se il compagno sta già vincendo la presa, l'AI prova a superarlo lo stesso, che nella Briscola a squadre è un errore. **Il miglioramento più grosso a parità di sforzo** sarebbe proprio questo: in `scegliCarta`, controllare se chi sta attualmente vincendo la presa è il compagno, e in quel caso "caricare" (giocare una carta da molti punti) invece di prendere. Sono poche righe, e sapere *quale* miglioramento faresti per primo è una risposta molto forte.

### D10. «`AudioManager` sta nel package `controller`. È logica di controllo?»
Non proprio: è un servizio, non un controllore. L'ho messo lì perché è il controller a decidere quando suona (carta giocata, presa, vittoria, sconfitta) e non volevo un package con dentro una classe sola. **In un progetto più grande** starebbe in un suo package (`audio` o `util`), perché non partecipa al flusso MVC.

### Le 3 cose che miglioreresti (impara queste, in quest'ordine)
1. **L'AI consapevole del compagno** — vedi D9: è il cambiamento che migliora di più il gioco vero.
2. **Eliminare la duplicazione della regola "chi batte chi"** — vedi D3: un metodo statico condiviso, così la regola vive in un posto solo.
3. **Chiudere l'incapsulamento del model** — vedi D4: liste non modificabili nei getter, così la view non può toccare lo stato.

---

## 8. Relazione e codice: i punti da controllare

Il prof legge la relazione **con il codice a fianco**. Queste sono le frasi che ho consegnato e che potrebbero generare una domanda:

| Frase nella relazione | Come sta davvero |
|---|---|
| *"l'ai riusa la stessa logica che uso nel tavolo"* | concettualmente sì, nel codice è **duplicata** (vedi D3) |
| *"una cosa simile al template method"* | è ereditarietà + metodo astratto, non Template Method (vedi §6) |
| *"nella view faccio gli aggiornamenti dentro SwingUtilities.invokeLater, così sono sicuro che la grafica si aggiorna sul thread giusto"* | corretto, ma è **ridondante** perché le notifiche arrivano già dall'EDT (vedi D6) |

Nessuna di queste è un errore grave, e nessuna va corretta ora che è consegnata: vanno **sapute**, così se il prof ci punta il dito rispondi con precisione invece di andare in difficoltà.

---

## 9. Come si dimostra che il progetto è tuo

Non lo dimostri dicendo "l'ho fatto io". Lo dimostri con quattro cose, e le hai tutte:

1. **Le decisioni con un perché concreto e un'alternativa scartata.** Non "ho usato il BoxLayout", ma "avevo il GridLayout e mi tagliava l'avatar, quindi sono passato al BoxLayout". Non "ho usato Properties", ma "ho scartato la serializzazione perché il file diventava binario". Chi copia sa il *cosa*, non il *cosa avevo provato prima*.
2. **Le verifiche numeriche che hai fatto.** Il mazzo somma 120. Le prese sono esattamente 10. Il conto della pesca: 27 = 6×4 + 3, e la carta di briscola chiude. Questi numeri li sa solo chi ha controllato che i conti tornassero.
3. **I difetti del tuo codice** (§7). È il segnale più forte di tutti.
4. **Il percorso**, non solo il risultato. [Resume.md](Resume.md) contiene i 14 step in cui l'hai costruito, incluso il fatto che il controller allo Step 6 aveva un metodo `avanzaAI()` che allo Step 8, provandolo dal vivo, hai dovuto trasformare in `prosegui()` perché serviva gestire anche la pausa sulla presa. **Raccontare un errore corretto in corsa vale più di dieci spiegazioni corrette.**

---

## 10. Da approfondire nei prossimi giorni

Sezioni che aggiungiamo mano a mano che studi, quando emergono i punti in cui ti blocchi:

- **[da approfondire]** Il diagramma delle classi: ripercorrerlo classe per classe e verificare che ogni relazione disegnata esista davvero nel codice (associazioni, ereditarietà, molteplicità).
- **[da approfondire]** Domande di teoria pura che il prof può fare partendo dal progetto: interfaccia vs classe astratta, `equals`/`hashCode`, generics, lambda ed espressioni method reference (`Carta::getPunti`), classi interne e anonime (i `MouseAdapter` in `GiocoPanel`).
- **[da approfondire]** Traccia scritta della presentazione iniziale di 5 minuti ("mi presenti il progetto?"), con i tempi.
- **[da approfondire]** Le domande di [Domande-Orale.md](Domande-Orale.md) rifatte in versione "risposta a voce", accorciate a 3 frasi ciascuna.
