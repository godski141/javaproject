# Resume — Come sto costruendo JBriscola

Questo file lo aggiorno a ogni step. Serve a me (studente) per capire e spiegare il progetto. NON va consegnato (resta fuori dallo ZIP, come CLAUDE.md).

---

## Decisioni prese all'inizio

- **Gioco**: Briscola a 4 giocatori, **2 vs 2 a squadre**. Io (umano) + 1 AI compagno contro 2 AI avversarie.
- **AI**: semplice, a regole base.
- **Profilo utente**: nickname, avatar, statistiche (giocate/vinte/perse) salvate su **file locale**.
- **GUI**: Java Swing.
- **Architettura**: MVC + Observer/Observable (richiesti dalla consegna).
- **Versione Java**: 17.
- **Package base**: `jbriscola`.

---

## Step 1 — Struttura del progetto Eclipse

Ho creato lo scheletro del progetto già pronto per Eclipse, così alla fine basta importarlo (`File > Import > Existing Projects into Workspace`).

Cosa c'è ora. **Il progetto Eclipse vero è la cartella `Jbriscola/`** (è lei che si zippa e consegna). La cartella esterna `java/` è solo lo spazio di lavoro e contiene i miei file di studio (CLAUDE.md, Resume.md) che NON vanno consegnati.

```
java/                 <- spazio di lavoro, NON si consegna
  Jbriscola/          <- PROGETTO ECLIPSE (questo si zippa)
    .project          <- file Eclipse: nome progetto + natura Java (standard, lo fa Eclipse stesso)
    .classpath        <- file Eclipse: sorgente in src/ e resources/, target Java 17
    src/
      jbriscola/
        model/        <- dati e logica del gioco (carte, mazzo, partita, giocatori, AI)
        view/         <- interfaccia grafica Swing
        controller/   <- collega model e view, gestisce gli eventi
    resources/
      cards/          <- immagini delle carte (le metto io)
      audio/          <- sample audio (li metto io)
      avatar/         <- immagini avatar profilo
```

**Perché 3 cartelle model/view/controller**: è l'architettura MVC. Il model non sa niente della grafica; la view mostra solo; il controller fa da tramite. L'Observer servirà al model per avvisare la view quando lo stato del gioco cambia (senza che il model conosca la view).

**Prossimo step**: progettare le classi del model (Carta, Seme, Mazzo) — il cuore dei dati del gioco.

---

## Nota su compilazione e testing (niente installazioni)

Sul PC c'è solo un JRE 8, che non basta per compilare. Però **Eclipse porta con sé un JDK completo** (JustJ openjdk 23). Quello lo uso per compilare e fare piccoli test, senza installare nient'altro.

Quando lavoro in Eclipse: importo il progetto, premo Run, compila lui. Per controllare la logica posso scrivere una piccola classe `Prova` con un `main` che stampa (da cancellare prima della consegna) oppure usare JUnit (incluso in Eclipse). Non lascio classi di test dentro `src/`.

---

## Step 2 — Model base: Seme, Carta, Mazzo

Ho scritto le prime tre classi del model, dentro `src/jbriscola/model/`.

**`Seme`** (enum): i quattro semi delle carte italiane — BASTONI, COPPE, DENARI, SPADE.

**`Carta`**: ha un seme e un valore da 1 a 10. È immutabile (i campi sono `final`, una volta creata non cambia). Metodo importante: `getPunti()`, che dà il valore in punti secondo la Briscola:
- Asso (1) = 11
- Tre (3) = 10
- Re (10) = 4
- Cavallo (9) = 3
- Fante (8) = 2
- tutte le altre = 0

Ho ridefinito `equals`/`hashCode` (due carte sono uguali se hanno stesso seme e valore) e `toString` (per stampe leggibili).

// Studiare lo stream
**`Mazzo`**: contiene le 40 carte. Nel costruttore le genero con uno **Stream** (per ogni seme, i valori 1-10) — questo copre la specifica sull'uso degli `Stream<T>`. Metodi: `mescola()` (usa `Collections.shuffle`), `pesca()` (toglie la carta in cima), `isVuoto()`, `carteRimaste()`.

**Verifica fatta**: il mazzo crea 40 carte e la somma totale dei punti è **120**, che è il punteggio corretto di una partita di Briscola. I punti delle singole carte tornano.

**Prossimo step**: il giocatore (umano e AI) e la mano di carte, poi le squadre.

---

## Step 3 — Giocatori, Tavolo e regole della presa

Ho aggiunto le classi che fanno giocare le carte.

**`Giocatore`** (astratta): la base comune. Ogni giocatore ha un nome, la **mano** (le carte che tiene) e le **carte vinte** (quelle prese vincendo le prese, servono per contare i punti a fine partita). Metodo astratto `scegliCarta(...)`: decide quale carta giocare. È astratto perché l'umano e l'AI lo fanno in modo diverso.

**`GiocatoreUmano`**: estende Giocatore. La carta non la sceglie il model, la sceglie l'utente cliccando nella view, quindi qui `scegliCarta` non decide niente (ritorna null), la scelta arriverà dal controller.

**`GiocatoreAI`**: estende Giocatore, strategia semplice a regole base:
- se apre il giro, gioca la carta che vale **meno punti** (non spreca i carichi);
- se risponde, cerca la carta **più economica con cui riuscirebbe a vincere** la presa; se può vincere e sul tavolo ci sono punti da prendere, la gioca; altrimenti scarta la più bassa.
//Studiare questo stream
Per decidere usa gli **Stream** (`min`, `filter`, `mapToInt`).

**`Tavolo`**: rappresenta la presa in corso, cioè le carte messe in questo giro con il giocatore che le ha giocate (classe interna `Giocata`). Sa qual è il **seme di apertura** (la prima carta giocata) e soprattutto sa calcolare il **vincitore** della presa secondo le regole della Briscola:
- chi gioca briscola batte chi non la gioca;
- a parità (entrambe briscola o stesso seme di apertura) vince la carta con **forza** maggiore;
- chi cambia seme senza giocare briscola non può vincere.

Per la forza ho aggiunto a `Carta` il metodo `getForza()`: l'ordine di Briscola è Asso > Tre > Re > Cavallo > Fante > 7 > 6 > 5 > 4 > 2. È diverso dai punti (es. il Tre vale 10 punti ma è meno forte dell'Asso): per questo servono due metodi separati, `getPunti()` e `getForza()`.

**Verifiche fatte** (tutte passate): la briscola batte la carta alta di un altro seme; senza briscola vince l'asso del seme di apertura; l'AI prende l'asso usando una briscola bassa; l'AI in apertura butta la carta bassa.

**Prossimo step**: le squadre (2 vs 2) e la classe Partita che gestisce il giro completo: distribuzione carte, turni, prese, scelta briscola, conteggio punti finali.

---

## Step 4 — Squadre, Observer/Observable e la Partita

Questo è lo step più importante del model: qui c'è la logica completa della partita e il pattern Observer richiesto dalla consegna.

**`Squadra`**: due giocatori che fanno coppia. `getPunti()` somma (con uno **Stream**) i punti di tutte le carte vinte dai due compagni.

**Observer/Observable** (package nuovo `jbriscola.observer`): la consegna chiede esplicitamente questo pattern. La classe `java.util.Observable` di Java è deprecata, quindi l'ho rifatto a mano (è anche più pulito da spiegare):
- `Observer` è un'interfaccia con un solo metodo `update(origine, arg)`: lo implementa chi vuole essere avvisato (la view).
- `Observable` è una classe astratta che tiene la lista degli observer e ha `addObserver`, `removeObserver` e `notifyObservers(arg)` che li avvisa tutti.

L'idea del pattern: il model non conosce la view. Quando lo stato cambia, il model chiama `notifyObservers(...)` e chi si è registrato (la view) reagisce. Così model e view restano separati, come vuole l'MVC.

**`Evento`** (enum): i tipi di notifica che la partita manda — PARTITA_INIZIATA, CARTA_GIOCATA, PRESA_CHIUSA, CARTE_PESCATE, PARTITA_FINITA. Li passo come `arg` di `notifyObservers`, così la view sa cosa è successo.

**`Partita`** (estende Observable): il cuore del gioco. Cosa fa:
- in `inizia()` mescola il mazzo, **scopre la briscola** (è l'ultima carta del mazzo, la tengo da parte e verrà pescata per ultima) e distribuisce **3 carte** a testa;
- i 4 giocatori sono in ordine di giro; le **squadre** sono i compagni seduti di fronte (posto 0 e 2 = "Noi", posto 1 e 3 = "Loro");
- `giocaCarta(c)` fa giocare la carta al giocatore di turno, la mette sul `Tavolo`, notifica, e fa avanzare il giro; quando hanno giocato tutti e quattro chiude la presa;
- `chiudiPresa()` calcola il vincitore (con le regole del Tavolo), gli assegna le carte, poi tutti **pescano** una carta partendo dal vincitore (l'ultimo a pescare prende la briscola scoperta quando il mazzo finisce); chi vince apre il giro dopo;
- a fine partita `vincitrice()` confronta i punti delle due squadre (null se 60 a 60, pareggio).

**Verifica fatta** (partita intera simulata con 4 AI per provare la logica): si chiudono esattamente **10 prese**, l'evento PARTITA_FINITA arriva all'observer, la somma dei punti delle due squadre è **120**, e a fine partita tutte le mani sono vuote. Tutto torna.

**Prossimo step**: il profilo utente con le statistiche salvate su file, poi si passa al controller e alla GUI Swing.

---

## Step 5 — Profilo utente e salvataggio su file

Copre la specifica del profilo: nickname, avatar, partite giocate/vinte/perse, e i dati devono restare anche dopo aver chiuso il gioco.

**`Profilo`**: i dati di un utente — nickname, avatar (nome del file immagine in `resources/avatar`) e le tre statistiche. Metodi `registraVittoria()` e `registraSconfitta()` che aggiornano i contatori a fine partita, e `setStatistiche(...)` usato quando ricarico il profilo dal file.

**`GestoreProfili`**: si occupa di leggere e scrivere i profili su un file di testo, `profili.properties`. Ho scelto il formato **properties** (testo, chiave=valore) invece della serializzazione binaria perché è leggibile e semplice da spiegare. Nel file salvo l'elenco dei nickname e, per ognuno, avatar e statistiche:

```
nicknames=Pippo
Pippo.avatar=avatar1.png
Pippo.giocate=3
Pippo.vinte=2
Pippo.perse=1
```

Metodi: `carica()` (legge dal file all'avvio, se esiste), `salva()` (riscrive tutto), `crea(nickname, avatar)` (nuovo profilo, rifiuta i nickname già esistenti), `trova(nickname)`. Uso gli **Stream** per cercare un profilo e per costruire l'elenco dei nickname.

**Verifica fatta**: creo un profilo, registro 2 vittorie e 1 sconfitta, salvo; poi con un gestore nuovo ricarico dal file e ritrovo le stesse statistiche e l'avatar; il nickname duplicato viene rifiutato. Il file generato è leggibile.

Nota: il file `profili.properties` verrà creato accanto al progetto quando si gioca; non è codice, va bene così.

**Prossimo step**: il controller, che collega la Partita (model) alla GUI, gestisce il turno dell'umano e fa giocare le AI; poi la GUI Swing vera e propria.

---

## Step 6 — Controller

Il controller è il pezzo dell'MVC che sta in mezzo: collega la partita (model) alla GUI (view) e decide cosa succede quando l'utente fa qualcosa.

**`GameController`**:
- `nuovaPartita(view)`: crea il giocatore umano (col nickname del profilo) e le 3 AI (Avversario 1, Compagno, Avversario 2), crea la `Partita`, **registra la view come observer** (così la view si aggiorna da sola) e la fa iniziare.
- `giocaUmano(carta)`: lo chiama la view quando clicco una mia carta. Controlla che sia il mio turno e che la carta sia in mano, poi la gioca nella partita.
- `avanzaAI()`: fa giocare le AI **una alla volta con un piccolo ritardo** (800 ms), così si vede la partita andare avanti invece di concludersi all'istante. Continua finché non tocca di nuovo all'umano o la partita finisce.
- `finePartita()`: a fine partita guarda chi ha vinto; se la squadra dell'umano ha vinto registra una vittoria nel profilo, altrimenti una sconfitta (in caso di pareggio non cambia niente), e **salva il profilo su file**.

**Scelta importante per il ritardo delle AI**: ho usato `javax.swing.Timer`, non i thread. Il Timer di Swing fa partire un'azione dopo un tempo restando sul thread della GUI, quindi è semplice e sicuro (con i thread veri si rischiano problemi con Swing). Dopo ogni giocata AI il controller richiama `avanzaAI()`, così le AI si concatenano da sole.

Questo step compila ma non l'ho testato da solo, perché il Timer ha bisogno del ciclo di eventi della GUI: lo verifico quando c'è la view, giocando davvero.

(Nota: nello Step 8 ho poi rivisto questo flusso. Il metodo `avanzaAI()` è diventato `prosegui()`, che oltre a far giocare le AI gestisce anche la chiusura ritardata della presa. Vedi Step 8.)

**Prossimo step**: la GUI Swing — finestra di gioco col tavolo, la mia mano cliccabile, la briscola e i punteggi. Estetica volutamente minima, da studente, con animazioni semplici.

---

## Nota asset — immagini delle carte

Ho preso le immagini delle carte dal repo https://github.com/mhamilt/Italian-decks (licenza **GPL-3.0**, da citare nella relazione, vedi `resources/cards/CREDITI.txt`).

**Attenzione (errore poi corretto)**: all'inizio avevo usato il mazzo *tarocco bolognese*, ma i file di quel mazzo erano numerati in modo strano (es. `denari_2.png` mostrava 6 denari): immagine e valore non combaciavano. Sono passato al mazzo **bresciane** dello stesso repo, che è numerato correttamente (verificato: `denari_2` = 2 denari, `denari_5` = 5, `spade_3` = 3). Il mazzo bresciane ha 52 carte, ho tenuto solo i valori **1-10** di ogni seme (40 carte) e scartato 11/12/13.

Le ho rinominate nel formato `seme_valore.png` (es. `denari_5.png`) e il retro è `retro.png`, tutte in `resources/cards/`. Così il codice della view può costruire il nome del file dal seme e dal valore della carta.

---

## Step 7 — GUI Swing (prima versione funzionante)

Ho fatto la grafica. È volutamente minima e da studente: layout Swing semplici, pochi colori, niente design curato.

Classi nel package `view`:

**`Immagini`**: carica le immagini delle carte da `resources/cards`, le ridimensiona a 80×130 e le tiene in una **cache** (così non rileggo lo stesso file ogni volta). Costruisce il nome del file dal seme e dal valore (es. `coppe_3.png`). Ha anche il retro per le carte coperte.

**`CartaPanel`**: disegna una singola carta. Se l'immagine c'è la mostra, altrimenti (fallback) disegna un rettangolo bianco con scritto valore e seme — così funziona anche senza immagini. Può mostrare il retro per le carte coperte.

**`ProfiloPanel`**: la schermata iniziale. Permette di scegliere un profilo già salvato (in una combo box), vederne le statistiche, oppure crearne uno nuovo con nickname e avatar. Il bottone "Gioca" avvia la partita col profilo scelto.

**`GiocoPanel`**: il tavolo di gioco, ed è un **Observer della partita**. Quando la partita notifica un cambiamento, ridisegna tutto: la briscola, i punteggi delle due squadre, le carte sul tavolo e la mia mano. Le carte della mia mano sono **cliccabili**: clicco una carta e (se è il mio turno) la gioco. A fine partita mostra un messaggio con l'esito (vinto/perso/pareggio). Importante: gli aggiornamenti li faccio dentro `SwingUtilities.invokeLater`, perché le notifiche possono arrivare dal Timer delle AI e Swing va aggiornato sul suo thread (l'EDT).

**`JBriscola`**: la finestra principale e il **main** del gioco (come richiede la consegna). Usa un **CardLayout** per passare dalla schermata del profilo a quella di gioco. Quando premo "Gioca", crea il controller e il pannello di gioco e cambia schermata.

**Verifica fatta**: il progetto intero compila e la finestra si avvia senza errori. La partita vera e propria (creare profilo, cliccare le carte, vedere giocare le AI) va provata interagendo, quindi la testo giocando in Eclipse.

**Prossimo step**: provare una partita completa dal vivo e sistemare quello che non torna; poi l'audio (AudioManager) e qualche animazione semplice.

---

## Step 8 — Prova dal vivo e correzioni

Ho provato il gioco davvero (lanciandolo) e ho sistemato diverse cose.

**Setup Eclipse / compilazione**: sul PC non c'è un JDK installato, ma Eclipse ne porta uno suo (JustJ openjdk 23) che uso per compilare e lanciare durante lo sviluppo. In Eclipse, all'inizio gli import non funzionavano: il `.classpath` era troppo rigido (aveva `resources` come cartella di sorgenti e la JRE legata a una versione precisa). L'ho semplificato: solo `src` come sorgente, JRE generica (`JRE_CONTAINER`) che Eclipse risolve da solo, niente modalità a moduli. Così gli import si risolvono.

**Bug della presa (4 carte)**: durante la partita sul tavolo vedevo solo 3 carte invece di 4. Il motivo: appena veniva giocata la quarta carta, il model chiudeva subito la presa e svuotava il tavolo nello stesso istante, quindi non si faceva in tempo a vedere le quattro carte. Ho cambiato il flusso: ora il model mette la quarta carta e si ferma (`tavoloPieno()` diventa vero); è il **controller** che, dopo una pausa di 1,2 secondi (`RITARDO_PRESA`), chiama `chiudiPresa()`. Così le quattro carte restano visibili un attimo, poi la presa si chiude. Il controller ora ha un unico metodo `prosegui()` che coordina tutto: chiude la presa se il tavolo è pieno, fa giocare un'AI col suo ritardo, oppure aspetta il click dell'umano.

**Carte di gioco italiane = 3 in mano**: piccolo chiarimento sulle regole — in Briscola si tengono **3 carte** in mano (non di più), e dopo ogni presa si pesca una carta per tornare a 3.

**Distinguere i compagni di squadra**: sul tavolo ogni carta ora ha sopra il **nome di chi l'ha giocata** ("Tu", "Compagno", "Avversario 1/2") e un **bordo colorato**: verde per la mia squadra, rosso per gli avversari. Così si capisce subito di chi è ogni carta.

**Nome della carta sotto ogni carta**: sia in mano sia sul tavolo, sotto ogni immagine c'è scritto "valore di seme" (es. "5 di denari"), per leggere facilmente la carta.

**Ritorno al menu a fine partita**: quando la partita finisce, il messaggio con l'esito mostra anche il punteggio finale, e premendo OK si **torna alla schermata del profilo**. La schermata del profilo viene ricreata ogni volta, così le **statistiche sono aggiornate** (la vittoria/sconfitta appena salvata si vede subito). Per farlo, `GiocoPanel` riceve un `Runnable` (`tornaAlMenu`) che la finestra principale gli passa.

**Prossimo step**: audio (AudioManager) per i suoni di carta giocata/presa/fine partita, e qualche animazione semplice (carta che si muove, fade).

---

## Step 9 — Audio (AudioManager)

Copre la specifica sulla riproduzione di sample audio.

**`AudioManager`** (nel package `controller`): è un **singleton** (una sola istanza in tutto il programma, come l'esempio dell'appendice della consegna). Ha un metodo `play(nomeFile)` che apre un file dalla cartella `resources/audio` e lo riproduce con `Clip` di Java Sound (la versione "JDK>9" dell'appendice). Importante: se il file non esiste, `play` non fa niente — così il gioco funziona anche senza i suoni, senza andare in errore.

I suoni sono agganciati nel `GameController`:
- `carta.wav` quando si gioca una carta (umano e AI);
- `presa.wav` quando si chiude una presa;
- `vittoria.wav` / `sconfitta.wav` a fine partita, in base all'esito.

**Conversione mp3 → wav**: avevo scaricato i suoni in **mp3** da Pixabay, ma Java Sound non riproduce gli mp3 (legge wav/PCM). Li ho convertiti in **wav** (PCM 16 bit, 44.1 kHz) e tengo solo i wav in `resources/audio` (fonte e licenza in `resources/audio/CREDITI.txt`).

**Verifica fatta**: ho controllato che Java riesca ad aprire tutti e quattro i wav con `Clip` (durate corrette: carta/presa ~1s, vittoria/sconfitta ~2s) e ho riascoltato i suoni giocando.

**Prossimo step**: qualche animazione semplice (es. la carta giocata che si muove verso il centro, un piccolo fade), per coprire la specifica su animazioni ed effetti.

---

## Step 10 — Animazioni ed effetti (fade + scaling)

Copre la specifica su animazioni ed effetti speciali. Sono effetti semplici, ma è utile capire *come* funzionano per poterli spiegare.

### Idea di fondo: come si fa un'animazione in Swing

Un'animazione non è altro che **ridisegnare lo stesso componente tante volte di seguito cambiando un po' un valore ogni volta**. Per esempio, se la trasparenza passa da 0 a 1 in tanti piccoli passi e fra un passo e l'altro ridisegno, l'occhio vede una dissolvenza.

Per scandire i passi uso un **`javax.swing.Timer`**: è un timer che ogni tot millisecondi esegue un'azione. A ogni "tick" cambio il valore (trasparenza o scala) e chiamo `repaint()`, che dice a Swing di ridisegnare. Quando il valore arriva al massimo, fermo il timer. Uso il Timer di Swing (non i thread) perché esegue l'azione sul thread della grafica (l'EDT), quindi è sicuro disegnare lì.

Tutto il disegno avviene nel metodo `paintComponent` di `CartaPanel`, che riceve un oggetto `Graphics`. Lo converto in **`Graphics2D`**, che è la versione più potente e permette trasparenza e trasformazioni.

### Effetto 1 — Fade (dissolvenza)

`CartaPanel` ha un campo `alpha` (da 0 = invisibile a 1 = pieno). In `paintComponent` imposto:

```
g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
```

`AlphaComposite` dice a Graphics2D "disegna tutto con questa trasparenza". Se `alpha` è 0.3, la carta viene disegnata al 30% di opacità. Animando `alpha` da 0 a 1 con il Timer, la carta **compare in dissolvenza**.

### Effetto 2 — Scaling (ingrandimento)

`CartaPanel` ha un campo `scala` (1 = dimensione normale, 0.5 = metà, 1.15 = un po' più grande). Per ingrandire uso le trasformazioni di Graphics2D. Il trucco è ingrandire **rispetto al centro**, altrimenti la carta "scivolerebbe" verso un angolo. Per farlo:

```
g2.translate(w/2, h/2);   // sposto l'origine al centro della carta
g2.scale(scala, scala);   // ingrandisco/rimpicciolisco
g2.translate(-w/2, -h/2); // riporto l'origine al suo posto
```

`scale(2,2)` significa "da qui in poi disegna tutto grande il doppio". Mettendo il centro come origine prima di scalare, la carta cresce restando centrata.

### Dove uso gli effetti

- **Pop-in della carta giocata** (metodo `popIn`): quando una carta arriva sul tavolo, parte trasparente e piccola (`alpha=0`, `scala=0.5`) e con un Timer cresce e diventa opaca insieme. Effetto "la carta sbuca". Nel `GiocoPanel`, quando ridisegno il tavolo, chiamo `popIn()` solo sull'**ultima** carta, cioè quella appena giocata.
- **Hover sulle carte in mano** (metodo `setScala`): quando passo il mouse sopra una mia carta, la ingrandisco a `1.15`; quando esco, torna a `1`. Lo gestisco con un `MouseListener` (`mouseEntered` / `mouseExited`) sulle carte della mano. Dà un piccolo feedback visivo su quale carta sto per giocare.

### Riassunto da raccontare

> Le animazioni sono fatte ridisegnando la carta più volte con un `javax.swing.Timer`, cambiando ogni volta un valore. Per il fade cambio la trasparenza con `AlphaComposite`; per l'ingrandimento uso `Graphics2D.scale` centrato sulla carta. La carta giocata fa un "pop-in" (fade + crescita), e le carte in mano si ingrandiscono al passaggio del mouse.

**Prossimo step**: rifiniture finali (avatar nel profilo, eventuale icona finestra), poi generazione della Javadoc e stesura della relazione con il diagramma delle classi.

---

## Step 11 — Avatar nel profilo

Prima l'avatar era solo un campo di testo che salvavo ma non mostravo mai: inutile. L'ho reso vero.

**Immagini**: ho messo 4 immagini (uiFaces, abstract avatars) in `resources/avatar`, rinominate `avatar1.jpg`...`avatar4.jpg` (vedi `resources/avatar/CREDITI.txt`). Sono JPEG, e Java li legge senza problemi con `ImageIO`.

**In `Immagini`** ho aggiunto due metodi:
- `avatarDisponibili()`: restituisce (con uno **Stream**) la lista dei file avatar presenti nella cartella, leggendoli a runtime. Così se ne aggiungo altri li trova da solo.
- `avatar(nomeFile, lato)`: carica un avatar ridimensionato a un quadrato della dimensione richiesta, con la stessa **cache** delle carte.

**In `ProfiloPanel`**: al posto del campo testo, ora mostro un **bottone-immagine per ogni avatar** disponibile. Clicco quello che voglio e si evidenzia con un bordo blu (è l'avatar scelto per il nuovo profilo). Quando seleziono un profilo dalla lista, vedo il suo **avatar** insieme alle statistiche. Alla creazione del profilo salvo il nome del file avatar scelto.

**Fix del layout (avatar croppato)**: all'inizio il pannello usava un `GridLayout(0,1)`, che dà a ogni riga la **stessa altezza**: l'avatar da 64px veniva schiacciato e tagliato in basso. Ho cambiato in **`BoxLayout`** verticale, che rispetta la dimensione preferita di ogni elemento, quindi l'avatar si vede intero. È una cosa utile da ricordare: in Swing il *layout manager* decide come vengono dimensionati i componenti, e scegliere quello giusto evita che le immagini vengano deformate.

**Prossimo step**: generazione della Javadoc (cartella `doc/` dentro il progetto), poi il diagramma delle classi e la relazione.

---

## Step 12 — Javadoc

La consegna chiede la documentazione generata con Javadoc, in una cartella dentro il progetto.

**Cos'è la Javadoc**: i commenti scritti col formato `/** ... */` sopra classi e metodi vengono letti dallo strumento `javadoc` (incluso nel JDK), che li trasforma in un sito HTML navigabile (una pagina per classe, con metodi, parametri, descrizioni), come la documentazione ufficiale di Java. Attenzione: i commenti normali `//` NON finiscono nella Javadoc, solo quelli `/** */`.

**Cosa ho sistemato**: ogni classe aveva già il suo commento `/** */`. Ho aggiunto i commenti Javadoc (con i tag `@param` per i parametri e `@return` per il valore restituito) sui **metodi pubblici principali** — quelli con un po' di logica: `Carta.getPunti/getForza`, `Mazzo.pesca`, `Tavolo.vincitore`, `Partita.inizia/giocaCarta/chiudiPresa/vincitrice`, `Giocatore.scegliCarta`, `GestoreProfili.trova/crea`, e i costruttori importanti. I getter banali (es. `getSeme`) li ho lasciati senza commento: uno studente non documenta ogni singolo getter, sarebbe ridondante. Per i metodi con `@Override` non ho riscritto il commento, perché la Javadoc eredita quello del metodo del padre.

I commenti li ho tenuti **asciutti**, niente spiegazioni lunghe.

**Generazione**: la Javadoc si genera con il comando
```
javadoc -d doc -sourcepath src -subpackages jbriscola -encoding UTF-8
```
(`-d doc` = cartella di output, `-sourcepath src` = dove sono i sorgenti, `-subpackages jbriscola` = documenta tutti i package). In Eclipse si fa anche da menu `Project > Generate Javadoc...`. Il risultato è la cartella `doc/` dentro il progetto, con `doc/index.html` come pagina iniziale (in tutto una quarantina di pagine HTML).

**Nota sui warning**: alla generazione escono dei warning "no comment" sui getter e i campi privati non documentati. Sono solo avvisi, non errori: la Javadoc viene generata lo stesso. Va bene così, è normale non documentare ogni getter.

**Prossimo step**: il diagramma delle classi (da disegnare su draw.io ed esportare in PDF) e la relazione.

---

## Step 13 — Diagramma delle classi

La consegna chiede il diagramma delle classi in PDF. L'ho scritto in formato testuale **Mermaid** (file `diagramma-classi.mmd`, sta nella cartella di lavoro `java/`, non nel progetto Eclipse), così posso generarlo e modificarlo facilmente.

**Come ottenere il PDF**: apro https://mermaid.live , incollo il contenuto del file, vedo il diagramma e lo esporto in PDF. In alternativa si può incollare in draw.io (Insert > Advanced > Mermaid).

**Cosa contiene**: tutte le classi divise per package (model, view, controller, observer), con i loro campi e metodi (visibilità `+`/`-`, tipi), gli enum marcati come `<<enumeration>>`, e le relazioni fra le classi:
- ereditarietà (`extends`): `Partita` estende `Observable`, `GiocatoreUmano` e `GiocatoreAI` estendono `Giocatore`;
- implementazione (`implements`): `GiocoPanel` implementa `Observer`;
- composizione/aggregazione: `Partita` contiene `Mazzo`, `Tavolo`, i `Giocatori` e le `Squadre`; `Tavolo` contiene le `Giocata`; ecc.;
- dipendenze (usa): i collegamenti del controller e della view verso il model.

Ho impostato il livello di dettaglio e lo stile (tutti i membri, label sulle relazioni, molteplicità tipo "4 giocatori" / "40 carte") prendendo come riferimento un diagramma di esempio del corso, così risulta nello stile che si aspetta il docente.

Nota: Mermaid mostra lo stesso contenuto ma con un aspetto leggermente diverso da draw.io/StarUML. Se serve un look identico all'esempio, lo stesso contenuto si può ridisegnare in draw.io.

**Prossimo step**: la relazione (PDF) con matricola, dati, decisioni di progettazione per ogni specifica, design pattern usati e dove, uso degli Stream, note di sviluppo.

---

## Step 14 — Relazione

Ho scritto la relazione (file `Relazione-JBriscola.md` nella cartella di lavoro). L'ho scritta in **Markdown** così la posso incollare in Notion ed esportare in PDF (`••• > Export > PDF`).

Come modello ho seguito la struttura della relazione di un progetto simile dello stesso corso (JTrash): frontespizio con i dati, introduzione al gioco, una sezione di decisioni di progettazione con **una sottosezione per ogni specifica**, poi i design pattern, l'uso degli Stream e le note di sviluppo.

Contenuto della relazione:
1. **Intestazione**: nome, matricola, corso (da compilare con i miei dati — li ho lasciati come `[DA COMPILARE]` per non sbagliarli).
2. **Introduzione**: cos'è la Briscola, la variante 2 vs 2 scelta, le regole base.
3. **Decisioni di progettazione**, una per specifica: profilo utente (persistenza su file properties), gestione della partita e AI a regole semplici, GUI Swing e audio, animazioni.
4. **Design pattern**: MVC (i tre package), Observer/Observable (fatto a mano perché quello standard è deprecato), più Singleton (AudioManager) e template method (Giocatore astratto).
5. **Uso degli Stream**: elenco dei punti precisi del codice dove uso gli stream e perché.
6. **Note di sviluppo**: niente dipendenze esterne, crediti delle risorse, Javadoc, versione Java.

**Cosa resta da fare a mano sulla relazione**: compilare nome e matricola, e aggiungere in Notion gli **screenshot** del gioco e l'immagine del **diagramma delle classi** (come faceva la relazione di esempio), per valorizzare il lavoro.

---

## Stato della consegna

A questo punto il progetto copre tutte le richieste:
- codice completo (model, view, controller) con **MVC** e **Observer/Observable**;
- partita completa: umano + 1 AI contro 2 AI, a squadre;
- profilo utente con statistiche salvate su file;
- GUI Swing, audio, animazioni;
- uso degli **Stream**;
- **Javadoc** nella cartella `doc/`;
- **diagramma delle classi** (da esportare in PDF da `diagramma-classi.mmd`);
- **relazione** (da esportare in PDF da `Relazione-JBriscola.md`).

Prima della consegna: compilare i dati nella relazione, esportare i due PDF (diagramma e relazione), e **zippare la cartella `Jbriscola/`** (NON i file di lavoro come CLAUDE.md, Resume.md, ANALISI-JTRASH.md, che restano fuori).
