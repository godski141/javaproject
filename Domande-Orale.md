# JBriscola — Domande d'orale (macro) con risposte

File di studio per l'orale. Domande "macro" (concetti, scelte, architettura), non micro-dettagli di codice. Le risposte sono argomentate: puoi leggerle, capirle e ridirle a parole tue.

---

## A. Architettura MVC

### A1. Cos'è il pattern MVC e perché lo hai usato?
MVC sta per Model-View-Controller ed è un pattern architetturale che divide un'applicazione in tre parti con responsabilità separate:
- **Model**: i dati e la logica di gioco. Non sa niente della grafica.
- **View**: l'interfaccia che mostra i dati all'utente. Non contiene logica di gioco.
- **Controller**: fa da tramite, riceve gli input dell'utente e coordina model e view.

L'ho usato perché è richiesto dalla specifica, ma soprattutto perché rende il codice ordinato: la logica della Briscola è indipendente dall'interfaccia. Se domani volessi cambiare la GUI (o farne una da terminale) non dovrei toccare il model. La separazione rende anche più facile ragionare su un pezzo per volta.

### A2. Come hai diviso concretamente le classi nei tre ruoli?
- **Model**: `Carta`, `Mazzo`, `Seme`, `Giocatore` (con `GiocatoreUmano` e `GiocatoreAI`), `Tavolo`, `Squadra`, `Partita`, `Evento`, `Profilo`, `GestoreProfili`.
- **View**: `JBriscola` (la finestra col main), `ProfiloPanel`, `GiocoPanel`, `CartaPanel`, `Immagini`.
- **Controller**: `GameController` (gestisce il flusso della partita e gli input) e `AudioManager`.

### A3. Come comunicano fra loro model, view e controller?
- Il **controller** chiama direttamente i metodi del **model** (es. `partita.giocaCarta(...)`) e legge il suo stato.
- Il **model** non conosce la view: per avvisarla usa il pattern **Observer**. La partita notifica e la view, registrata come observer, si aggiorna.
- La **view** chiama il controller quando l'utente fa qualcosa (es. clic su una carta → `controller.giocaUmano(...)`).

Quindi le dipendenze vanno in una direzione sola: view e controller conoscono il model, ma il model non conosce loro.

### A4. Il MVC "puro" e il MVC con Observer sono la stessa cosa?
Sono complementari. MVC dice *come dividere* le responsabilità. Observer è il *meccanismo* con cui il model avvisa la view dei cambiamenti senza conoscerla. La specifica chiedeva entrambi proprio perché l'Observer è il modo pulito di collegare model e view dentro un'architettura MVC.

---

## B. Observer / Observable

### B1. Cos'è il pattern Observer/Observable?
È un pattern in cui un oggetto "osservabile" (Observable) tiene una lista di "osservatori" (Observer) e li avvisa quando il suo stato cambia. Gli osservatori si registrano sull'osservabile; quando succede qualcosa, l'osservabile chiama un metodo su ciascuno di loro. Serve a disaccoppiare chi genera l'evento da chi reagisce.

### B2. Come l'hai implementato nel progetto?
Ho creato un package `observer` con:
- un'interfaccia `Observer` con il metodo `update(origine, arg)`;
- una classe astratta `Observable` che tiene la lista degli observer e ha i metodi `addObserver`, `removeObserver` e `notifyObservers`.

La classe `Partita` estende `Observable`; `GiocoPanel` implementa `Observer` e si registra sulla partita. Quando la partita cambia stato manda una notifica con un valore dell'enum `Evento` (carta giocata, presa chiusa, partita finita...), e la view si ridisegna.

### B3. Perché non hai usato `java.util.Observable`?
Perché è **deprecata da Java 9**. Java consiglia di non usarla più (tra l'altro era una classe e non un'interfaccia, quindi obbligava all'ereditarietà, ed era poco flessibile). Reimplementarla a mano è semplice, mi dà controllo su cosa passare nelle notifiche, e mi fa capire davvero come funziona il pattern.

### B4. Cosa passi nella notifica e perché un enum?
Passo un valore dell'enum `Evento`. Così la view sa *che tipo* di cambiamento è avvenuto e può reagire in modo diverso (per esempio, mostrare la schermata di fine partita solo all'evento `PARTITA_FINITA`). Un enum è più sicuro e leggibile di una stringa: niente errori di battitura, e i valori possibili sono fissati.

### B5. Che problema di thread c'è con l'Observer qui?
Le notifiche possono arrivare dal `Timer` che fa giocare le AI. Swing va aggiornato sul suo thread (l'Event Dispatch Thread). Per sicurezza, nella view eseguo l'aggiornamento dentro `SwingUtilities.invokeLater`, che garantisce che il codice grafico giri sul thread giusto.

---

## C. Java Swing e GUI

### C1. Perché Swing e non JavaFX?
La specifica permetteva entrambi; ho scelto **Swing** perché è incluso nel JDK senza dipendenze aggiuntive, è quello visto a lezione, ed è sufficiente per il tipo di interfaccia che mi serviva. Volevo un'estetica semplice, da progetto d'esame, non un prodotto grafico curato.

### C2. Come passi da una schermata all'altra?
La finestra principale `JBriscola` usa un **CardLayout**, un layout manager che tiene più pannelli sovrapposti e ne mostra uno alla volta. All'avvio mostro il pannello del profilo; quando l'utente preme "Gioca", passo al pannello di gioco. A fine partita torno al pannello del profilo (ricreandolo, così le statistiche sono aggiornate).

### C3. Cos'è un layout manager? Quali hai usato?
Un layout manager è l'oggetto che decide come vengono posizionati e dimensionati i componenti dentro un contenitore. Ho usato:
- **CardLayout** per cambiare schermata;
- **BorderLayout** per la struttura della schermata di gioco (alto/centro/basso);
- **FlowLayout** per mettere in fila le carte;
- **BoxLayout** nel profilo, perché rispetta le dimensioni preferite dei componenti (con GridLayout l'avatar veniva schiacciato).

Saper scegliere il layout giusto evita che i componenti vengano deformati.

### C4. Come disegni le carte?
La classe `CartaPanel` estende un componente Swing e ridefinisce `paintComponent`, dove disegno l'immagine della carta. Le immagini vengono caricate e ridimensionate dalla classe `Immagini`, che usa una cache per non rileggere lo stesso file ogni volta. Se un'immagine manca, disegno la carta come rettangolo con valore e seme, così il gioco resta utilizzabile.

### C5. Come gestisci il click su una carta?
Aggiungo un `MouseListener` alle carte della mano. Al click, se è il turno dell'umano, chiamo `controller.giocaUmano(carta)`. La view non decide nulla sulla logica: passa solo l'azione al controller.

### C6. Cos'è l'Event Dispatch Thread (EDT)?
È il thread di Swing su cui devono avvenire la creazione e l'aggiornamento dei componenti grafici. Se aggiorni la GUI da un altro thread rischi comportamenti imprevedibili. Per questo lancio l'interfaccia con `SwingUtilities.invokeLater` nel `main` e aggiorno la view sempre sull'EDT.

---

## D. Stream

### D1. Cosa sono gli Stream di Java?
Gli `Stream<T>` sono un modo dichiarativo di elaborare sequenze di dati. Invece di scrivere un ciclo che dice *come* iterare, descrivo *cosa* voglio fare con operazioni come `filter` (tieni gli elementi che...), `map` (trasforma ogni elemento), `reduce`/`sum` (aggrega), `min`/`max`, `findFirst`. Rendono il codice più compatto e leggibile.

### D2. Dove li hai usati e perché?
- **`Mazzo`**: creo le 40 carte combinando ogni seme con i valori 1-10 usando `flatMap`, invece di due cicli annidati.
- **`Squadra.getPunti`**: sommo i punti delle carte vinte dai due compagni con `flatMap` + `mapToInt(...).sum()`.
- **`GiocatoreAI`**: con `filter` e `min` trovo la carta più bassa o la più economica con cui vincere la presa.
- **`Tavolo`**: con `map` estraggo le sole carte dalle giocate.
- **`GestoreProfili`**: cerco un profilo con `filter` + `findFirst`, e costruisco l'elenco dei nickname con `map`.
- **`Immagini`**: ottengo la lista dei file avatar con uno stream sui file della cartella.

In tutti questi casi lo stream esprime l'intenzione in modo più diretto di un ciclo.

### D3. Differenza tra operazioni intermedie e terminali?
Le **intermedie** (`filter`, `map`) restituiscono un altro stream e sono *pigre*: non fanno nulla finché non arriva un'operazione terminale. Le **terminali** (`sum`, `collect`, `findFirst`, `min`) fanno partire l'elaborazione e producono un risultato. Uno stream si consuma una volta sola.

### D4. Gli stream sono sempre la scelta migliore?
No. Sono ottimi per operazioni di trasformazione/filtro/aggregazione su collezioni, dove rendono il codice chiaro. Per logiche con molti effetti collaterali o salti di flusso, a volte un ciclo normale è più leggibile. Li ho usati dove davvero semplificavano.

---

## E. Logica di gioco (Briscola)

### E1. Spiega le regole base che hai implementato.
Mazzo da 40 carte, 4 semi, valori 1-10. Si scopre la briscola (ultima carta del mazzo). Ognuno tiene 3 carte e ne pesca una dopo ogni presa. Vince la presa chi gioca la briscola più alta; senza briscole, la carta più alta del seme di apertura. Punti: Asso 11, Tre 10, Re 4, Cavallo 3, Fante 2, le altre 0. Totale 120 punti, vince chi supera 60.

### E2. Come decidi chi vince una presa?
Nel `Tavolo` confronto le carte giocate. Una carta ne batte un'altra se: è briscola e l'altra no; oppure, a parità (entrambe briscola o stesso seme di apertura), se ha forza maggiore. Una carta di seme diverso dall'apertura e non briscola non può vincere. Scorro le giocate tenendo la "migliore" finché non ho il vincitore.

### E3. Perché distingui "punti" e "forza" della carta?
Perché non coincidono. Il Tre vale 10 punti ma è meno forte dell'Asso (11). I punti servono al conteggio finale; la forza serve a decidere chi vince la presa. Per questo `Carta` ha due metodi: `getPunti()` e `getForza()`.

### E4. Come funziona la tua AI? È intelligente?
È un'AI semplice, a regole, come previsto dal livello del progetto. Se apre il giro gioca la carta che vale meno punti (non spreca i carichi). Se risponde, cerca la carta più economica con cui può vincere la presa; se può vincere e ci sono punti sul tavolo, prende, altrimenti scarta la più bassa. Non fa conteggi avanzati né memoria delle carte uscite: è prevedibile ma corretta secondo le regole.

### E5. Come gestisci i turni e l'avanzamento della partita?
Il controller ha un metodo che a ogni passo decide: se il tavolo è pieno (4 carte) chiude la presa dopo una breve pausa; se tocca a un'AI la fa giocare dopo un ritardo; se tocca all'umano aspetta il suo click. Le mosse delle AI sono scandite da un `javax.swing.Timer` così la partita procede in modo visibile.

### E6. Perché un Timer e non i thread?
Il `Timer` di Swing esegue l'azione sul thread della grafica, quindi è sicuro aggiornare la GUI. Con i thread "veri" dovrei stare attento a non toccare Swing dal thread sbagliato. Per un gioco a turni come questo il Timer è più semplice e sicuro.

### E7. Come gestisci la pesca quando il mazzo sta per finire?
Dopo ogni presa tutti pescano una carta, partendo dal vincitore. Quando il mazzo è finito, l'ultimo a pescare prende la carta di briscola scoperta. Quando nessuno ha più carte in mano, la partita è finita.

---

## F. Persistenza (profilo)

### F1. Come salvi il profilo e perché in quel formato?
Salvo su un file di testo in formato **properties** (`profili.properties`), gestito dalla classe `GestoreProfili`. Ho scelto properties perché è leggibile, si usa con le sole classi standard di Java (`java.util.Properties`) e non richiede librerie esterne. Salvo nickname, avatar e le tre statistiche per ogni profilo.

### F2. Perché non JSON o serializzazione?
Il JSON avrebbe richiesto una libreria esterna (es. un .jar), e volevo restare con Swing puro senza dipendenze. La serializzazione binaria avrebbe prodotto un file non leggibile e legato alle classi. Properties è il giusto compromesso di semplicità per pochi dati semplici.

### F3. Quando vengono aggiornate e salvate le statistiche?
A fine partita il controller guarda chi ha vinto: se ha vinto la squadra dell'umano registra una vittoria, altrimenti una sconfitta (in caso di pareggio non cambia nulla), poi salva su file. Così le statistiche sopravvivono alla chiusura del gioco.

---

## G. Design pattern (oltre MVC e Observer)

### G1. Quali altri pattern hai usato?
- **Singleton** per `AudioManager`: una sola istanza che gestisce l'audio in tutto il programma, accessibile con `getInstance()`. Ha senso perché l'audio è una risorsa condivisa unica.
- **Template method** (in forma semplice) nella gerarchia `Giocatore`: la classe astratta definisce il comportamento comune e lascia alle sottoclassi l'implementazione di `scegliCarta`, che cambia tra umano e AI.

### G2. Perché Giocatore è una classe astratta?
Perché umano e AI condividono molto (nome, mano, carte vinte, regole comuni) ma differiscono in *come scelgono la carta*. La classe astratta raccoglie il comune e obbliga le sottoclassi a definire `scegliCarta`. Evita codice duplicato e modella bene la relazione "è un tipo di giocatore".

---

## H. Audio e animazioni

### H1. Come funziona l'audio?
La classe `AudioManager` (singleton) riproduce i sample con `Clip` di Java Sound, sul modello dell'esempio in appendice alla consegna. I suoni sono: carta giocata, presa, vittoria, sconfitta. Se un file manca non succede nulla, così il gioco gira anche senza suoni. Ho convertito i file da mp3 a wav perché Java Sound non legge gli mp3.

### H2. Come hai fatto le animazioni?
Un'animazione è ridisegnare il componente più volte cambiando un valore, scandito da un `javax.swing.Timer`: a ogni tick aggiorno il valore e chiamo `repaint()`. Ho due effetti: il *fade* (cambio la trasparenza con `AlphaComposite`) e lo *scaling* (cambio la dimensione con `Graphics2D.scale`, centrato sulla carta). La carta giocata fa un "pop-in" (fade + ingrandimento), e le carte in mano si ingrandiscono al passaggio del mouse.

---

## I. Scelte generali / metodo

### I1. Hai usato dipendenze esterne?
No, solo le librerie standard di Java e Swing. Era una scelta voluta per tenere il progetto semplice e compilabile ovunque senza configurazioni.

### I2. Come hai strutturato il progetto?
Il progetto Eclipse è la cartella `Jbriscola`, con i sorgenti in `src` divisi nei package `model`, `view`, `controller`, `observer`, le risorse (carte, audio, avatar) in `resources`, e la documentazione Javadoc in `doc`. La classe `JBriscola` contiene il `main`.

### I3. Cosa miglioreresti se avessi più tempo?
Un'AI più intelligente (che ricordi le carte uscite e valuti meglio quando far prendere il compagno), un'estetica più curata, e magari la scelta della difficoltà. Ma per le specifiche richieste l'implementazione attuale è completa e corretta.

### I4. Qual è stata la difficoltà principale?
Sincronizzare la logica della partita con l'aggiornamento dell'interfaccia: all'inizio la quarta carta della presa non si vedeva perché il tavolo si svuotava subito. L'ho risolto facendo gestire al controller la chiusura ritardata della presa con un Timer, e aggiornando la GUI sul thread corretto.
