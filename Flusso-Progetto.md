# JBriscola — Il progetto spiegato dall'avvio alla fine partita

Documento di lavoro. NON va nello ZIP di consegna (come CLAUDE.md, Resume.md, Studio-Orale.md).

**A cosa serve.** [Studio-Orale.md](Studio-Orale.md) è il *piano di studio* (cosa studiare, in che ordine, in 5 giorni). Questo file invece è la **spiegazione continua del progetto**, scritta come la racconteresti al prof: si parte dal `main` e si arriva al salvataggio delle statistiche, seguendo il codice vero, riga per riga dove serve.

**Come leggerlo.** Le fasi sono in ordine cronologico di esecuzione: quello che leggi al punto 3 succede davvero dopo il punto 2, quando il gioco gira. Ogni fase ha in fondo uno o più riquadri:

> 🔥 **ZONA CALDA** — è qui che il prof può scavare. Sono i punti in cui la domanda successiva arriva quasi sicuramente, e dove una risposta vaga si vede subito.

Le zone calde sono raccolte anche in fondo (§11), ordinate per priorità, così l'ultimo giorno le ripassi tutte insieme.

---

## 0. Il progetto in 60 secondi (la risposta a "mi presenta il progetto?")

> JBriscola è un gioco di carte in Java Swing: una partita di Briscola a quattro giocatori, due contro due a squadre, dove io sono un giocatore umano e gli altri tre sono giocatori artificiali. Il mio compagno è un'AI, i due avversari sono AI.
>
> L'architettura è MVC con Observer/Observable, come richiesto dalla consegna. Il model contiene le carte, il mazzo, i giocatori e la partita, e non sa niente della grafica. La view è Swing. Il controller sta in mezzo e gestisce il flusso dei turni.
>
> C'è un profilo utente con nickname, avatar e statistiche salvate su file, così restano fra una sessione e l'altra. Ci sono i suoni per le azioni principali e due animazioni sulle carte. Gli Stream li ho usati dove serviva aggregare o filtrare collezioni, in undici punti.

Poi fermati. Non elencare tutte le classi: lascia che sia lui a scegliere dove approfondire.

---

## 1. La mappa: chi conosce chi

Quattro package, e la cosa importante è la **direzione delle frecce**:

```
   view  ───────>  controller  ───────>  model
     ^                                     │
     │                                     │
     └──────── observer (interfaccia) <─────┘
              il model notifica senza sapere chi ascolta
```

| Package | Classi | Ruolo |
|---|---|---|
| `model` | Carta, Seme, Mazzo, Giocatore, GiocatoreUmano, GiocatoreAI, Tavolo, Squadra, Partita, Evento, Profilo, GestoreProfili | dati e regole del gioco |
| `view` | JBriscola, ProfiloPanel, GiocoPanel, CartaPanel, Immagini | tutto ciò che si vede |
| `controller` | GameController, AudioManager | coordina, decide quando succede cosa |
| `observer` | Observer, Observable | il canale di notifica model → view |

**La regola che rende vera la separazione**: nel `model` non c'è **un solo import di `javax.swing` o `java.awt`**, e nessuna classe del model importa `view` o `controller`. È verificabile in tre secondi e vale più di qualunque spiegazione.

La view invece conosce il controller (gli passa i click) e legge il model (per disegnarlo). È un accoppiamento accettabile e voluto: la view può *leggere* lo stato, ma non lo *modifica* mai direttamente — passa sempre dal controller.

---

## 2. FASE 1 — L'avvio dell'applicazione

Punto di partenza: [JBriscola.java:50](Jbriscola/src/jbriscola/view/JBriscola.java#L50).

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new JBriscola().setVisible(true));
}
```

Il `main` non costruisce direttamente la finestra: **incoda** la costruzione sull'Event Dispatch Thread. Poi il costruttore ([JBriscola.java:19](Jbriscola/src/jbriscola/view/JBriscola.java#L19)) fa quattro cose:

1. imposta titolo, chiusura (`EXIT_ON_CLOSE`), dimensione 700×500 e centra la finestra con `setLocationRelativeTo(null)`;
2. crea il `CardLayout` e lo imposta come layout del frame;
3. crea il `GestoreProfili` — e **qui parte subito la lettura del file** `profili.properties`;
4. chiama `mostraMenu()`, che costruisce la schermata del profilo e la mostra.

> 🔥 **ZONA CALDA — Perché `invokeLater` nel main?**
> Perché Swing **non è thread-safe** e ha una regola precisa: tutti i componenti grafici vanno creati e modificati su un solo thread, l'**Event Dispatch Thread**. Il thread `main` non è l'EDT: è un thread qualsiasi che parte con la JVM. `SwingUtilities.invokeLater` mette il codice in coda all'EDT, che lo eseguirà quando è pronto.
> **Se te lo chiede più a fondo**: l'EDT è il thread che processa la coda degli eventi (click, tasti, timer) e che chiama i `paintComponent`. Se costruissi la GUI dal `main` mentre l'EDT inizia già a disegnarla, avresti due thread che toccano gli stessi componenti — il risultato è imprevedibile: componenti che non appaiono, disegni parziali, blocchi.
> **Da studiare bene**: la differenza fra `invokeLater` (asincrono, incoda e torna subito) e `invokeAndWait` (blocca finché non è eseguito).

> 🔥 **ZONA CALDA — Perché `CardLayout`?**
> Ho due schermate (profilo e gioco) e devo passare dall'una all'altra dentro **la stessa finestra**. Il `CardLayout` tiene più pannelli sovrapposti come un mazzo di carte e ne mostra uno alla volta, identificato da un nome: `layout.show(getContentPane(), "gioco")`.
> **Alternativa scartata**: aprire una seconda `JFrame`. Esteticamente brutto (due finestre) e più complicato da gestire (chiusura, posizione, focus).
> **Il limite che devi conoscere**: ogni volta che torno al menu creo un `ProfiloPanel` nuovo e lo aggiungo, senza rimuovere il vecchio — i pannelli si accumulano. Funziona (`show` mostra l'ultimo aggiunto con quel nome, l'ho verificato), ma è uno spreco. Vedi §7 D7 di [Studio-Orale.md](Studio-Orale.md).

---

## 3. FASE 2 — La schermata del profilo

### Cosa succede al caricamento

`GestoreProfili` ([GestoreProfili.java:21](Jbriscola/src/jbriscola/model/GestoreProfili.java#L21)) nel costruttore chiama subito `carica()` ([:59](Jbriscola/src/jbriscola/model/GestoreProfili.java#L59)):

- se `profili.properties` non esiste, esce e basta (prima esecuzione: nessun profilo, nessun errore);
- altrimenti carica il file con `Properties.load`;
- legge la chiave `nicknames`, che contiene l'elenco separato da virgole;
- per ogni nickname ricostruisce un `Profilo` leggendo `nick.avatar`, `nick.giocate`, `nick.vinte`, `nick.perse`.

Il formato del file è questo:

```properties
nicknames=pippo,pluto
pippo.avatar=avatar1.png
pippo.giocate=7
pippo.vinte=4
pippo.perse=3
```

`leggiInt` ([:88](Jbriscola/src/jbriscola/model/GestoreProfili.java#L88)) incapsula il `parseInt` in un try/catch che ritorna 0: se il file è corrotto a mano, il gioco parte lo stesso con le statistiche azzerate invece di crashare.

### Cosa vede l'utente

`ProfiloPanel` ([ProfiloPanel.java:41](Jbriscola/src/jbriscola/view/ProfiloPanel.java#L41)) monta: una `JComboBox` con i profili esistenti, l'anteprima dell'avatar, le statistiche, un campo per il nickname nuovo, la griglia di avatar cliccabili, e il bottone "Gioca".

Il `JComboBox` ha un listener ([:104](Jbriscola/src/jbriscola/view/ProfiloPanel.java#L104) circa) che a ogni cambio chiama `aggiornaProfiloMostrato()` ([:147](Jbriscola/src/jbriscola/view/ProfiloPanel.java#L147)): rilegge il profilo selezionato e aggiorna avatar e statistiche.

La scelta dell'avatar ([:118](Jbriscola/src/jbriscola/view/ProfiloPanel.java#L118)) è fatta con un `JButton` per ogni immagine trovata nella cartella; al click salvo il nome file in `avatarScelto` e metto un bordo blu sul bottone scelto togliendolo dagli altri.

> 🔥 **ZONA CALDA — Perché `Properties` e non altro?**
> È una classe standard di Java, il formato è chiave=valore leggibile, e non serve scrivere nemmeno una riga di parsing.
> **Perché non la serializzazione Java** (`Serializable` + `ObjectOutputStream`): il file diventa binario e illeggibile, e soprattutto si rompe se cambio la classe `Profilo` (aggiungere un campo invalida i file salvati prima).
> **Perché non JSON**: servirebbe una libreria esterna (Gson, Jackson) e la consegna dice di stare sullo standard. Con quattro campi per profilo non ne vale la pena.
> **Il limite vero, da sapere prima che te lo chieda**: l'elenco dei nickname lo tengo come stringa separata da virgole, quindi **un nickname che contiene una virgola romperebbe il file** al ricaricamento. Non c'è validazione su questo in `crea()`. La soluzione sarebbe validare il nickname in ingresso, o salvare un contatore `numeroProfili` e usare chiavi indicizzate (`profilo.0.nickname`).

> 🔥 **ZONA CALDA — L'interfaccia `Avvio` (spiegata per bene)**
>
> **Il problema.** Quando premo "Gioca", qualcuno deve far partire la partita: creare il `GameController`, creare il `GiocoPanel`, cambiare schermata. Quel qualcuno è la finestra `JBriscola`. Ma il pannello non deve sapere chi è: deve solo poter avvisare.
>
> **La soluzione ingenua** sarebbe passargli la finestra: `public ProfiloPanel(GestoreProfili gestore, JBriscola finestra)`. Funziona, ma (a) le due classi si conoscono a vicenda e il pannello non è più usabile altrove, e (b) gli do troppo potere — avendo l'oggetto intero potrebbe chiamare qualunque metodo pubblico della finestra, mentre me ne serve **uno solo**.
>
> **Cosa fa l'interfaccia** ([ProfiloPanel.java:37](Jbriscola/src/jbriscola/view/ProfiloPanel.java#L37)):
> ```java
> public interface Avvio {
>     void avviaPartita(Profilo profilo);
> }
> ```
> Non descrive un oggetto, descrive una **capacità**: "esiste un metodo che riceve un `Profilo` e non ritorna niente". Il costruttore diventa `ProfiloPanel(GestoreProfili gestore, Avvio avvio)`, cioè il pannello dice: *"dammi qualcosa capace di avviare una partita dato un profilo, non mi interessa chi sei"*. È come lasciare un solo bottone da premere invece delle chiavi di casa.
>
> **Come si incastra.** In `JBriscola.mostraMenu()` ([JBriscola.java:36](Jbriscola/src/jbriscola/view/JBriscola.java#L36)) passo `this::iniziaGioco`, che si legge "il metodo `iniziaGioco` di questo oggetto qui". Funziona perché le firme combaciano — `void avviaPartita(Profilo)` contro `void iniziaGioco(Profilo)`: stesso parametro, stesso ritorno, **i nomi non contano**. Siccome `Avvio` ha un solo metodo astratto, Java costruisce da solo l'implementazione.
>
> **Il giro completo al click**: premo Gioca → parte il listener ([:93](Jbriscola/src/jbriscola/view/ProfiloPanel.java#L93)) → controlla che ci sia un profilo → chiama `avvio.avviaPartita(p)` → la chiamata finisce su `JBriscola.iniziaGioco(p)`. Il pannello ha chiamato un metodo della finestra **senza mai nominare la classe `JBriscola`**: cercala dentro `ProfiloPanel.java`, non c'è.
>
> **Tre domande di rimbalzo probabili:**
> - *«Dove salvi `avvio`? Non vedo il campo.»* Non c'è: è solo un parametro del costruttore, e la lambda del bottone lo **cattura**, portandoselo dietro anche dopo la fine del costruttore. Per questo Java pretende che i parametri catturati siano final o "effectively final".
> - *«Perché qui un'interfaccia tua e per il ritorno al menu un `Runnable`?»* Perché `Runnable` ha `void run()`, **senza parametri**: per tornare al menu non devo passare niente, per avviare la partita devo passare il `Profilo`.
> - *«E `Consumer<Profilo>`?»* Avrebbe funzionato identicamente. Ho preferito un nome mio perché al punto di chiamata si legge meglio: `avvio.avviaPartita(p)` dice cosa succede, `consumer.accept(p)` no.
>
> **Il nome del pattern**: è una **callback**, la stessa idea del `Runnable tornaAlMenu` passato al `GiocoPanel`. Un'interfaccia con un solo metodo astratto si chiama **interfaccia funzionale** e può essere soddisfatta da una lambda o da un method reference.

---

## 4. FASE 3 — L'avvio della partita

L'utente preme "Gioca". Il listener del bottone controlla che ci sia un profilo selezionato e chiama `avvio.avviaPartita(p)` → cioè `JBriscola.iniziaGioco(p)` ([JBriscola.java:41](Jbriscola/src/jbriscola/view/JBriscola.java#L41)):

```java
private void iniziaGioco(Profilo p) {
    GameController controller = new GameController(p, gestore);
    GiocoPanel gioco = new GiocoPanel(controller, this::mostraMenu);
    add(gioco, "gioco");
    layout.show(getContentPane(), "gioco");
    gioco.avvia();
}
```

Nota l'ordine: prima costruisco e mostro il pannello, **poi** chiamo `avvia()`. Se invertissi, la partita partirebbe con il pannello non ancora visibile.

`GiocoPanel.avvia()` ([GiocoPanel.java:68](Jbriscola/src/jbriscola/view/GiocoPanel.java#L68)) chiama `controller.nuovaPartita(this)` ([GameController.java:41](Jbriscola/src/jbriscola/controller/GameController.java#L41)), che fa il montaggio vero:

```java
umano = new GiocatoreUmano(profilo.getNickname());
List<GiocatoreAI> bot = new ArrayList<>();
bot.add(new GiocatoreAI("Avversario 1"));
bot.add(new GiocatoreAI("Compagno"));
bot.add(new GiocatoreAI("Avversario 2"));

partita = new Partita(umano, bot);
partita.addObserver(view);     // <-- qui la view si aggancia al model
partita.inizia();
prosegui();
```

Nel costruttore di `Partita` ([Partita.java:30](Jbriscola/src/jbriscola/model/Partita.java#L30)) la lista diventa `[umano, Avversario 1, Compagno, Avversario 2]` e le squadre si formano così:

```java
squadraA = new Squadra("Noi",  giocatori.get(0), giocatori.get(2));  // umano + Compagno
squadraB = new Squadra("Loro", giocatori.get(1), giocatori.get(3));  // i due avversari
```

> 🔥 **ZONA CALDA — Perché le squadre sono 0-2 contro 1-3?**
> Perché nella Briscola a quattro i compagni siedono **uno di fronte all'altro**, mai vicini: alternando i posti, fra due compagni c'è sempre un avversario. Questo è anche il motivo per cui "Compagno" è il **secondo** bot della lista e non il primo — deve finire in posizione 2.
> **Domanda di rimbalzo probabile**: *"e se volessi 3 giocatori o una partita 1 contro 1?"* La risposta onesta: la struttura regge il numero variabile in molti punti (uso `giocatori.size()` e non `4` costante), ma il costruttore assume rigidamente quattro giocatori e due squadre da due. Andrebbe generalizzato passando le squadre dall'esterno.

> 🔥 **ZONA CALDA — Il momento della registrazione**
> `partita.addObserver(view)` è **l'unica riga** in tutto il progetto che collega model e view, ed è nel controller — non nel model, non nella view. È il controller che sa che quella partita e quel pannello vanno insieme.
> **Se ti chiede "e se ci fossero due view?"**: chiamo `addObserver` due volte e `Partita` non cambia di una riga. Vedi §4 di [Studio-Orale.md](Studio-Orale.md) per la trattazione completa dell'Observer.

---

## 5. FASE 4 — La preparazione del tavolo

`Partita.inizia()` ([Partita.java:47](Jbriscola/src/jbriscola/model/Partita.java#L47)):

```java
mazzo.mescola();
cartaBriscola = mazzo.pesca();     // la carta scoperta
briscola = cartaBriscola.getSeme(); // il seme di briscola per tutta la partita

for (int i = 0; i < 3; i++)
    for (Giocatore g : giocatori)
        g.aggiungiInMano(mazzo.pesca());

turno = 0;
primoDiMano = giocatori.get(0);
notifyObservers(Evento.PARTITA_INIZIATA);
```

Il doppio ciclo distribuisce **a giro**: prima una carta a testa, poi la seconda, poi la terza — come si fa davvero, non tre carte in blocco a ciascuno. Il ciclo esterno sono le carte, quello interno i giocatori.

`Mazzo` ([Mazzo.java:14](Jbriscola/src/jbriscola/model/Mazzo.java#L14)) genera le 40 carte con due `for` annidati (4 semi × valori 1-10), `mescola()` usa `Collections.shuffle`, e `pesca()` ([:31](Jbriscola/src/jbriscola/model/Mazzo.java#L31)) toglie **l'ultimo** elemento della lista.

> 🔥 **ZONA CALDA — "Ma la briscola non dovrebbe essere l'ultima carta del mazzo?"**
> Domanda molto probabile, perché nel codice sembra il contrario: la briscola è la **prima** carta pescata. La risposta: nel gioco vero la carta di briscola si mette scoperta *sotto* il mazzo, e viene presa dall'ultimo che pesca. Nel codice la tolgo subito dal mazzo e la tengo da parte in `cartaBriscola`; poi in `pesca()` ([Partita.java:111](Jbriscola/src/jbriscola/model/Partita.java#L111)) c'è la regola che **quando il mazzo è finito, chi deve pescare riceve `cartaBriscola`**. L'effetto è identico a quello reale, ma senza dover gestire una posizione speciale dentro la lista.

> 🔥 **ZONA CALDA — `pesca()` toglie dalla fine, non dall'inizio**
> ```java
> return carte.remove(carte.size() - 1);
> ```
> **Perché dalla fine?** Perché su un `ArrayList` rimuovere l'ultimo elemento costa O(1), mentre rimuovere il primo costa O(n): tutti gli altri elementi vanno spostati indietro di una posizione. Il mazzo si comporta come una pila (LIFO). Siccome il mazzo è comunque mescolato, prendere dalla cima o dal fondo è equivalente dal punto di vista del gioco.
> **Da studiare bene**: la differenza di costo fra `ArrayList` e `LinkedList` su inserimento/rimozione in testa e in coda, e perché `ArrayList` è il default sensato.

---

## 6. FASE 5 — Il motore dei turni

Questo è il cuore del controller, ed è la parte che il prof guarda più volentieri perché è dove si vede se hai capito il modello a eventi di Swing.

### `prosegui()` — il metodo che decide tutto

[GameController.java:77](Jbriscola/src/jbriscola/controller/GameController.java#L77). Ad ogni chiamata guarda lo stato della partita e sceglie **una fra quattro strade**:

| Condizione | Cosa fa |
|---|---|
| il tavolo è pieno (4 carte) | avvia un `Timer` da **1200 ms**, poi `chiudiPresa()`, suono, e **richiama `prosegui()`** |
| la partita è finita | `finePartita()` |
| tocca all'umano | **non fa niente e ritorna** — il flusso riparte dal click |
| tocca a un'AI | avvia un `Timer` da **800 ms**, l'AI sceglie e gioca, e **richiama `prosegui()`** |

La frase da dire: *"il flusso non è un ciclo `while`, è una catena di richiami che passano dai Timer. Si interrompe da sola quando tocca a me, e riparte quando clicco."*

### Il turno umano

Quando tocca all'umano `prosegui()` ritorna e non succede più niente: il programma è **fermo in attesa di un evento**. L'evento arriva dal `MouseListener` montato su ogni carta della mano ([GiocoPanel.java:143](Jbriscola/src/jbriscola/view/GiocoPanel.java#L143)), che chiama `controller.giocaUmano(c)` ([GameController.java:65](Jbriscola/src/jbriscola/controller/GameController.java#L65)):

```java
public void giocaUmano(Carta c) {
    if (partita.giocatoreDiTurno() != umano)
        return;                       // non tocca a te
    if (!umano.getMano().contains(c))
        return;                       // carta non tua

    partita.giocaCarta(c);
    AudioManager.getInstance().play("carta.wav");
    prosegui();
}
```

> 🔥 **ZONA CALDA — Perché due controlli e non uno?**
> Sono due condizioni diverse. Il primo protegge dai click **fuori turno** (clicco mentre le AI stanno ancora giocando). Il secondo protegge da una carta **che non ho in mano** — non può succedere con l'interfaccia attuale, perché disegno solo le carte della mia mano, ma il controller non deve fidarsi di chi lo chiama. È programmazione difensiva: il controller è il confine fra la view e il model, e quello è il punto giusto dove validare.

### L'avanzamento del turno

Dentro `Partita.giocaCarta()` ([Partita.java:71](Jbriscola/src/jbriscola/model/Partita.java#L71)):

```java
Giocatore g = giocatoreDiTurno();
g.giocaCarta(c);          // la toglie dalla mano
tavolo.gioca(g, c);       // la mette sul tavolo, ricordando chi l'ha giocata

notifyObservers(Evento.CARTA_GIOCATA);

if (tavolo.getGiocate().size() < giocatori.size())
    turno = (turno + 1) % giocatori.size();
```

Il `% 4` fa girare l'indice in tondo: 0→1→2→3→0. Senza, alla quarta carta `turno` diventerebbe 4 e `giocatori.get(4)` lancerebbe `IndexOutOfBoundsException`.

> 🔥 **ZONA CALDA — Perché l'`if` davanti al modulo?**
> Perché **quando il tavolo è pieno il turno non deve avanzare**. Il prossimo a giocare non è "quello dopo", è **il vincitore della presa**, che può essere chiunque dei quattro. Se il modulo avanzasse comunque, dopo la quarta carta avrei un turno senza senso. Lascio l'indice fermo e sarà `chiudiPresa()` a riassegnarlo al vincitore con `turno = giocatori.indexOf(vincitore)`.
> È anche il punto in cui il model lascia spazio ai tempi dell'interfaccia: la partita si "congela" con le quattro carte a video finché il controller non decide di chiudere.

> 🔥 **ZONA CALDA — `javax.swing.Timer` e non un `Thread`**
> Il `Timer` di Swing esegue il suo `ActionListener` **sull'EDT**, cioè lo stesso thread su cui Swing disegna. Con un `Thread` normale (o peggio `Thread.sleep`) modificherei lo stato del gioco da un thread diverso mentre l'EDT ridisegna: comportamento imprevedibile.
> `setRepeats(false)` perché voglio uno sparo singolo, non un timer periodico. E chiamo comunque `stop()` dentro il listener per sicurezza.
> **Domanda di rimbalzo quasi certa**: *"cosa succederebbe con `Thread.sleep(800)` dentro il listener?"* Risposta: il listener gira **sull'EDT**, quindi `sleep` congelerebbe l'EDT — l'interfaccia diventerebbe completamente insensibile per 800 ms, non si ridisegnerebbe e non risponderebbe ai click. È l'errore classico di chi inizia con Swing.
> **Attenzione a non confondere**: esistono tre classi `Timer` in Java (`javax.swing.Timer`, `java.util.Timer`, `java.util.concurrent`). Io uso quella di Swing, ed è l'unica corretta qui.

---

## 7. FASE 6 — La giocata dell'AI

Il ramo AI di `prosegui()`:

```java
Timer t = new Timer(RITARDO_AI, e -> {
    ((Timer) e.getSource()).stop();
    Giocatore g = partita.giocatoreDiTurno();
    Carta scelta = g.scegliCarta(partita.getTavolo(), partita.getBriscola());
    if (scelta == null && g.haCarte())
        scelta = g.getMano().get(0);
    if (scelta != null) {
        partita.giocaCarta(scelta);
        AudioManager.getInstance().play("carta.wav");
        mosseGiocate++;
        System.out.println(g.getNome() + " gioca " + scelta + " ...");
    }
    prosegui();
});
```

La logica decisionale è in `GiocatoreAI.scegliCarta()` ([GiocatoreAI.java:19](Jbriscola/src/jbriscola/model/GiocatoreAI.java#L19)), due regole:

**1. Se apre il giro** (`tavolo.isVuoto()`): gioca la carta che vale meno punti, per non sprecare i carichi quando non sa cosa succederà.

**2. Se risponde**: calcola i punti già sul tavolo, poi cerca la carta **più economica con cui vincerebbe**:

```java
int puntiSulTavolo = tavolo.getCarte().stream().mapToInt(Carta::getPunti).sum();

Carta vincente = mano.stream()
        .filter(c -> vinceConQuesta(c, tavolo, briscola))
        .min(Comparator.comparingInt(Carta::getPunti))
        .orElse(null);

if (vincente != null && puntiSulTavolo > 0)
    return vincente;

return cartaPiuBassa(mano);
```

La condizione `puntiSulTavolo > 0` è la parte "intelligente": prendere una presa da zero punti spendendo un Asso è una perdita netta, quindi non lo fa.

`cartaPiuBassa` ([:44](Jbriscola/src/jbriscola/model/GiocatoreAI.java#L44)) usa un **comparatore composto**: `comparingInt(Carta::getPunti).thenComparingInt(Carta::getForza)`. A parità di punti — e le carte da 0 punti sono tante — sceglie la meno forte. Senza il `thenComparing` scarterebbe una liscia a caso.

> 🔥 **ZONA CALDA — La logica duplicata**
> `vinceConQuesta` ([:51](Jbriscola/src/jbriscola/model/GiocatoreAI.java#L51)) chiama `battuta` ([:60](Jbriscola/src/jbriscola/model/GiocatoreAI.java#L60)), che ha **lo stesso identico corpo** di `Tavolo.batte` ([Tavolo.java:91](Jbriscola/src/jbriscola/model/Tavolo.java#L91)). È la duplicazione più fastidiosa del progetto ed è successa perché `Tavolo.batte` è privato.
> **Come lo sistemeresti**: un metodo statico condiviso, es. `Carta.batte(Carta a, Carta b, Seme briscola)`, chiamato da entrambi — così la regola vive in un posto solo.
> ⚠️ **Attenzione**: la relazione consegnata dice che l'AI *"riusa la stessa logica del tavolo"*. Concettualmente è vero, nel codice è **copiata**. Se il prof lo nota, ammettilo subito.

> 🔥 **ZONA CALDA — "La tua AI è intelligente?"**
> No, e va detto con sicurezza perché è una scelta di scope dichiarata. Non conta le carte uscite, non stima le briscole rimaste, e soprattutto **non sa di avere un compagno**: se il compagno sta già vincendo la presa, l'AI prova a superarlo lo stesso — che nella Briscola a squadre è un errore.
> **Il miglioramento che citerei per primo**: in `scegliCarta`, controllare se chi sta attualmente vincendo la presa è il compagno, e in quel caso "caricare" (giocare una carta da molti punti) invece di prendere. Sono poche righe, e sapere *quale* miglioramento faresti per primo è una risposta forte.

> 🔥 **ZONA CALDA — Il `null` di `GiocatoreUmano.scegliCarta`**
> `scegliCarta` è astratto in `Giocatore` ([Giocatore.java:60](Jbriscola/src/jbriscola/model/Giocatore.java#L60)), ma `GiocatoreUmano` ([GiocatoreUmano.java:13](Jbriscola/src/jbriscola/model/GiocatoreUmano.java#L13)) ritorna `null`, perché la sua scelta arriva dalla view. È il punto più discutibile del model.
> Nota che la riga `if (scelta == null && g.haCarte())` nel controller è una **rete di sicurezza** che esiste proprio a causa di quel `null`.
> **Come lo sistemeresti**: togliere `scegliCarta` dalla classe base e lasciarlo solo su `GiocatoreAI`, oppure estrarre una `Strategia` come oggetto separato.

---

## 8. FASE 7 — La chiusura della presa e la pesca

Quando la quarta carta è a terra, `prosegui()` prende il ramo del tavolo pieno: aspetta 1200 ms (per farti *vedere* le quattro carte) e poi chiama `Partita.chiudiPresa()` ([Partita.java:93](Jbriscola/src/jbriscola/model/Partita.java#L93)):

```java
Giocatore vincitore = tavolo.vincitore(briscola);
vincitore.aggiungiCarteVinte(tavolo.raccogliCarte());
tavolo.pulisci();
notifyObservers(Evento.PRESA_CHIUSA);

primoDiMano = vincitore;
turno = giocatori.indexOf(vincitore);

pesca();

if (giocatori.stream().noneMatch(Giocatore::haCarte))
    notifyObservers(Evento.PARTITA_FINITA);
```

> 🔥 **ZONA CALDA — L'ordine delle righe è significativo**
> `tavolo.pulisci()` avviene **prima** di `notifyObservers(PRESA_CHIUSA)`. Quindi quando la view riceve quella notifica e ridisegna, **il tavolo è già vuoto**. Ed è esattamente il motivo per cui il ritardo di 1200 ms sta nel **controller, prima** di chiamare `chiudiPresa()`, e non dentro il model: il model non deve sapere niente di tempi e di animazioni, quelli sono un problema di presentazione.
> Se ti chiede *"perché non hai messo il ritardo dentro `chiudiPresa`?"*, questa è la risposta: metterlo lì significherebbe far entrare la logica dell'interfaccia dentro il model, rompendo la separazione MVC.

### Chi vince la presa

`Tavolo.vincitore()` ([Tavolo.java:76](Jbriscola/src/jbriscola/model/Tavolo.java#L76)) parte dalla prima giocata come "migliore finora" e la sfida con le successive usando `batte()`. Tre casi:

1. una è briscola e l'altra no → vince la briscola;
2. stesso seme → vince la forza maggiore;
3. semi diversi e nessuna briscola → la sfidante **non vince mai**.

> 🔥 **ZONA CALDA — "Dov'è il controllo sul seme di apertura?"**
> Domanda cattiva, perché `getSemeApertura()` esiste ([Tavolo.java:51](Jbriscola/src/jbriscola/model/Tavolo.java#L51)) ma `vincitore()` **non lo usa**. La risposta: è implicito nell'algoritmo. Parto dalla prima carta giocata — che *è* il seme di apertura — e una carta di seme diverso non-briscola non la batte mai (caso 3). Quindi il vincitore o segue il seme di apertura, o ha briscolato. Non serve un controllo esplicito.
> Onestà: `getSemeApertura()` di fatto non è usato da nessuna parte nel codice. Se te lo fa notare, è un residuo di quando pensavo di gestire la regola in modo esplicito.

### La pesca

`pesca()` ([Partita.java:111](Jbriscola/src/jbriscola/model/Partita.java#L111)) fa pescare tutti **partendo dal vincitore** (che è ora `primoDiMano`) e seguendo l'ordine del giro. Quando `mazzo.pesca()` ritorna `null` perché il mazzo è finito, chi sta pescando in quel momento riceve `cartaBriscola`.

> 🔥 **ZONA CALDA — Il conto delle carte (imparalo a memoria, fa un'ottima impressione)**
> 40 carte − 1 di briscola messa da parte − 12 distribuite = **27 nel mazzo**.
> Ogni presa si pescano 4 carte: 27 ÷ 4 = **6 giri pieni** (24 carte), **restano 3**.
> Al settimo giro pescano in tre dal mazzo e **il quarto prende la carta di briscola** — che infatti nel gioco reale è sempre l'ultima a uscire.
> Da lì il mazzo è vuoto, `pesca()` esce subito grazie alla guardia `if (mazzo.isVuoto() && cartaBriscola == null) return;`, e le ultime **3 prese** si giocano con le carte in mano.
> **Totale: 10 prese**, e i conti tornano esatti. Questo numero l'ho usato come verifica della logica.

---

## 9. FASE 8 — Il ridisegno e le animazioni

Ogni `notifyObservers` arriva a `GiocoPanel.update()` ([GiocoPanel.java:74](Jbriscola/src/jbriscola/view/GiocoPanel.java#L74)):

```java
public void update(Observable origine, Object arg) {
    SwingUtilities.invokeLater(() -> {
        aggiornaTutto();
        if (arg == Evento.PARTITA_FINITA)
            mostraEsito();
    });
}
```

`aggiornaTutto()` ([:83](Jbriscola/src/jbriscola/view/GiocoPanel.java#L83)) aggiorna le etichette (briscola, punteggi, "tocca a te") e richiama `disegnaTavolo()` e `disegnaMano()`, che fanno `removeAll()` e ricostruiscono i pannelli da zero, chiudendo con `revalidate()` + `repaint()`.

> 🔥 **ZONA CALDA — "Ridisegni tutto ogni volta? Non è inefficiente?"**
> Sì, ridisegno tutto, ed è una scelta consapevole: sul tavolo ci sono al massimo 4 carte e in mano 3, quindi il costo è irrilevante e il codice resta molto più semplice di una logica che aggiorna solo il pezzo cambiato. È una scelta di **proporzione**, non pigrizia.
> **`revalidate()` vs `repaint()`**: `revalidate()` dice al layout manager di ricalcolare posizioni e dimensioni (serve perché ho aggiunto/tolto componenti); `repaint()` chiede solo di ridisegnare. Dopo un `removeAll()` servono entrambi.

### Il disegno di una carta

`CartaPanel.paintComponent()` ([CartaPanel.java:67](Jbriscola/src/jbriscola/view/CartaPanel.java#L67)):

```java
super.paintComponent(g);
Graphics2D g2 = (Graphics2D) g;

g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

int w = getWidth(), h = getHeight();
g2.translate(w / 2.0, h / 2.0);
g2.scale(scala, scala);
g2.translate(-w / 2.0, -h / 2.0);

ImageIcon icona = coperta ? Immagini.retro() : Immagini.carta(carta);
if (icona != null) { g2.drawImage(icona.getImage(), 0, 0, this); return; }
// altrimenti disegno un rettangolo con valore e seme
```

> 🔥 **ZONA CALDA — Il triplo `translate`**
> È la domanda che si fa quasi sempre su questo metodo. `g2.scale()` ingrandisce **rispetto all'origine**, che è l'angolo in alto a sinistra: applicandolo da solo, la carta "scapperebbe" verso il basso a destra mentre cresce. Allora sposto l'origine al centro del componente, applico la scala, e riporto l'origine dov'era. Risultato: la carta cresce **restando ferma al centro**.
> **Da studiare bene**: `Graphics2D` accumula trasformazioni (`translate`, `scale`, `rotate`) in una matrice; l'ordine in cui le applichi cambia il risultato.

> 🔥 **ZONA CALDA — Perché `paintComponent` e non `paint`?**
> `paint()` disegna il componente *e* i suoi figli e il bordo; `paintComponent()` disegna solo il contenuto ed è il metodo che Swing prevede di far ridefinire. E `super.paintComponent(g)` va chiamato per primo, altrimenti resta sullo schermo quello che c'era disegnato prima.
> **Nota**: `CartaPanel` estende `JComponent`, non `JPanel`, perché mi serve solo una superficie su cui disegnare, senza le funzionalità aggiuntive di un pannello contenitore.

### L'animazione `popIn`

[CartaPanel.java:33](Jbriscola/src/jbriscola/view/CartaPanel.java#L33). Il concetto in una frase: *un'animazione è un valore che cambio un pochino a ogni tick di un Timer, seguito da `repaint()`*.

Qui parte da `alpha = 0` (invisibile) e `scala = 0.5` (metà), e a ogni tick di 25 ms fa `alpha += 0.1f` e `scala += 0.06f` finché entrambi non arrivano a 1.

**I numeri veri**, misurati eseguendo l'aritmetica float del codice:

| tick | tempo | alpha | scala |
|---|---|---|---|
| 1 | 25 ms | 0,10 | 0,56 |
| 5 | 125 ms | 0,50 | 0,80 |
| 9 | 225 ms | 0,90 | **1,04** |
| 10 | 250 ms | 1,0000001 | 1,0999 → **bloccati a 1** |

L'animazione dura quindi **10 tick, 250 ms**.

> 🔥 **ZONA CALDA — L'overshoot al tick 9**
> Se guardi la tabella: al tick 9 la scala è già a **1,04** ma `alpha` è ancora 0,9, quindi la condizione `alpha >= 1f && scala >= 1f` è falsa e il clamp non scatta — quel fotogramma viene disegnato **il 4% più grande del normale**. Al tick 10 entrambi superano 1 e vengono riportati esattamente a 1.
> Il risultato visivo è un piccolo "rimbalzo": la carta cresce, supera di poco la dimensione finale, e si assesta. Non era progettato, ma l'effetto è gradevole e l'ho tenuto.
> **Se ti chiede della precisione dei `float`**: `0.1f` non è rappresentabile esattamente in binario, infatti dopo dieci somme `alpha` vale 1,0000001 e non 1. Qui non è un problema perché la condizione è `>=` e i valori crescono sempre: al massimo l'animazione durerebbe un tick in più. Una versione più robusta conterebbe i tick con un `int` invece di confrontare float.

### Le immagini

`Immagini` ([Immagini.java:19](Jbriscola/src/jbriscola/view/Immagini.java#L19)) carica i PNG, li ridimensiona a 80×130 e li tiene in una `HashMap` statica. Senza cache, ogni `repaint()` rileggerebbe e riscalerebbe il file da disco — decine di volte al secondo.

Dettaglio da citare: **metto in cache anche il `null`**, così un file mancante non viene ricercato all'infinito. E se l'immagine manca, `CartaPanel` disegna comunque un rettangolo bianco con valore e seme: il gioco resta giocabile.

---

## 10. FASE 9 — La fine della partita

Dopo la decima presa nessuno ha più carte. `chiudiPresa()` emette `PARTITA_FINITA`, e il controller esegue `finePartita()` ([GameController.java:124](Jbriscola/src/jbriscola/controller/GameController.java#L124)):

```java
Squadra vincitrice = partita.vincitrice();
if (vincitrice != null && vincitrice.contiene(umano)) {
    profilo.registraVittoria();
    AudioManager.getInstance().play("vittoria.wav");
} else if (vincitrice != null) {
    profilo.registraSconfitta();
    AudioManager.getInstance().play("sconfitta.wav");
}
gestore.salva();
```

`Partita.vincitrice()` ([Partita.java:161](Jbriscola/src/jbriscola/model/Partita.java#L161)) confronta i punti delle due squadre e ritorna `null` in caso di pareggio (60-60).

`Squadra.getPunti()` ([Squadra.java:38](Jbriscola/src/jbriscola/model/Squadra.java#L38)) è lo Stream più interessante del progetto:

```java
return List.of(primo, secondo).stream()
        .flatMap(g -> g.getCarteVinte().stream())
        .mapToInt(Carta::getPunti)
        .sum();
```

Due giocatori, ognuno con una lista di carte vinte: `flatMap` **appiattisce le due liste in un unico flusso di carte**, che poi sommo. È l'unico punto in cui uso `flatMap` ed è quello da mostrare se ti chiede degli Stream.

> 🔥 **ZONA CALDA — L'ordine di esecuzione a fine partita (il punto più sottile del progetto)**
> Qui c'è una cosa che vale la pena saper spiegare, perché mostra che hai capito davvero come funziona l'EDT.
>
> `mostraEsito()` ([GiocoPanel.java:175](Jbriscola/src/jbriscola/view/GiocoPanel.java#L175)) apre un `JOptionPane`, che è **modale**: blocca l'esecuzione finché l'utente non preme OK. Poi chiama `tornaAlMenu.run()`, che ricrea la schermata del profilo leggendo le statistiche.
>
> Siccome `update()` incapsula tutto in `invokeLater`, la sequenza reale è:
> 1. `chiudiPresa()` notifica `PARTITA_FINITA` → `update()` **mette in coda** il lavoro e ritorna subito;
> 2. il controller esegue `finePartita()`: aggiorna le statistiche e **salva su file**;
> 3. solo ora l'EDT esegue il lavoro in coda: mostra il dialogo, e al click torna al menu con le **statistiche aggiornate**.
>
> **Senza `invokeLater`**, il dialogo modale si aprirebbe *dentro* `notifyObservers`, quindi dentro `chiudiPresa()`: il ritorno al menu avverrebbe **prima** che `finePartita()` aggiorni le statistiche, e vedresti i numeri della partita precedente.
>
> Quindi l'`invokeLater` qui **non è solo una garanzia sul thread: determina l'ordine delle operazioni.** ⚠️ Questo precisa quanto scritto in §7 D6 di [Studio-Orale.md](Studio-Orale.md), dove dico che è "ridondante": è ridondante per la *sicurezza sui thread* (le notifiche arrivano già dall'EDT), ma **non** per l'*ordine*.

> 🔥 **ZONA CALDA — Il pareggio non conta fra le partite giocate**
> `giocate++` sta dentro `registraVittoria()` e `registraSconfitta()` ([Profilo.java:48](Jbriscola/src/jbriscola/model/Profilo.java#L48)), e in caso di 60-60 il controller non chiama né l'uno né l'altro. Quindi `giocate` è sempre uguale a `vinte + perse` e il pareggio sparisce dalle statistiche.
> **Come lo sistemeresti**: un `registraPareggio()` che incrementa solo `giocate`, oppure spostare l'incremento in un `registraPartita()` chiamato sempre.

---

## 11. Le zone calde, in ordine di priorità

Se hai poco tempo, studia dall'alto verso il basso. Le prime cinque sono quelle che arrivano quasi sempre.

| # | Argomento | Dove | Fase |
|---|---|---|---|
| 1 | L'EDT: cos'è, perché `invokeLater` nel main, perché `Timer` e non `Thread` | GameController, JBriscola | §2, §6 |
| 2 | L'ordine a fine partita e perché `invokeLater` è determinante | GiocoPanel, GameController | §10 |
| 3 | Perché il turno **non** avanza quando il tavolo è pieno | Partita.giocaCarta | §6 |
| 4 | La regola di chi vince la presa, e perché il seme di apertura è implicito | Tavolo.vincitore/batte | §8 |
| 5 | Il conto delle carte: 27 = 6×4 + 3, dieci prese esatte | Partita.pesca | §8 |
| 6 | Il triplo `translate` nell'animazione | CartaPanel.paintComponent | §9 |
| 7 | La logica `batte`/`battuta` duplicata (e la relazione che dice "riusa") | GiocatoreAI, Tavolo | §7 |
| 8 | Il `null` di `GiocatoreUmano.scegliCarta` | Giocatore, GiocatoreUmano | §7 |
| 9 | Perché `Properties`, e il limite della virgola nel nickname | GestoreProfili | §3 |
| 10 | I limiti dell'AI e il primo miglioramento che faresti | GiocatoreAI | §7 |
| 11 | L'ordine di `pulisci()` e `notifyObservers` in `chiudiPresa` | Partita | §8 |
| 12 | L'overshoot al tick 9 e la precisione dei float | CartaPanel.popIn | §9 |

Per l'Observer e l'MVC in quanto tali, la trattazione completa è nella **§4 di [Studio-Orale.md](Studio-Orale.md)**; per i difetti del codice con la risposta pronta, la **§7** dello stesso file.
