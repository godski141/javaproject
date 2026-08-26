# JBriscola — Relazione di progetto

**Metodologie di Programmazione II — a.a. 2025/2026**
Università degli Studi di Roma "La Sapienza"
Corso di Laurea in Informatica

---

- **Nome e cognome:** [DA COMPILARE]
- **Numero di matricola:** [DA COMPILARE]
- **Corso:** Metodologie di Programmazione II, modalità presenza canale M-Z

---

## 1. Introduzione

Il presente documento rappresenta la relazione individuale relativa al progetto **JBriscola**, realizzato nell'ambito del corso di *Metodologie di Programmazione II*. L'obiettivo di questo progetto è applicare le competenze acquisite durante il corso nell'implementazione di un gioco di carte, in conformità con le specifiche fornite, ponendo particolare attenzione all'architettura del software e all'adozione dei design pattern richiesti.

### 1.1 Informazioni personali

Il sottoscritto, **[DA COMPILARE]**, iscritto al corso di *Metodologie di Programmazione II* in modalità di studio **presenza M-Z**, con numero di matricola **[DA COMPILARE]**, ha sviluppato il progetto *JBriscola* rispettando le linee guida e le specifiche indicate. Questa relazione descrive l'implementazione, le decisioni di progettazione, l'uso dei design pattern, l'utilizzo degli stream e le altre scelte effettuate durante lo sviluppo del gioco.

### 1.2 Obiettivo del progetto

L'obiettivo principale di *JBriscola* è lo sviluppo di un gioco di carte interattivo che permetta a un giocatore umano di affrontare avversari artificiali in una partita completa di Briscola. Il gioco include la gestione del profilo utente, con la personalizzazione del nickname e dell'avatar e il tracciamento delle partite giocate, vinte e perse. L'aspirazione è quella di realizzare un'esperienza di gioco completa e funzionale, mantenendo al tempo stesso un'architettura del software pulita e ben organizzata secondo il pattern MVC.

### 1.3 Il gioco della Briscola

La Briscola è un gioco di carte tradizionale italiano. Per il progetto ho scelto la variante a **quattro giocatori, due contro due a squadre**: il giocatore umano forma una coppia con un giocatore artificiale e sfida gli altri due giocatori artificiali. I punti delle carte vinte vengono sommati per squadra, e vince la coppia che a fine partita supera i 60 punti su un totale di 120.

Le regole fondamentali adottate nel progetto sono le seguenti. Si gioca con un mazzo di quaranta carte italiane, suddivise in quattro semi (bastoni, coppe, denari, spade) con valori da 1 a 10. All'inizio della partita viene scoperta la *briscola*, cioè il seme dominante, determinato dall'ultima carta del mazzo. Ogni giocatore tiene tre carte in mano e, dopo ogni presa, ne pesca una nuova fino a esaurimento del mazzo. In ciascuna presa vince chi gioca la briscola più alta; in assenza di briscole, vince la carta più alta del seme con cui è stata aperta la presa. La forza delle carte segue l'ordine tradizionale della Briscola (Asso, Tre, Re, Cavallo, Fante, e poi 7, 6, 5, 4, 2), che è diverso dal loro valore in punti (Asso 11, Tre 10, Re 4, Cavallo 3, Fante 2, le restanti 0).

---

## 2. Decisioni di progettazione

In questa sezione vengono descritte le decisioni chiave di progettazione prese durante lo sviluppo del progetto *JBriscola*. Saranno esposte le strategie adottate per soddisfare ciascuna delle specifiche fornite, come la gestione del profilo utente, la gestione delle partite, l'interfaccia grafica, l'audio, le animazioni, l'uso dei design pattern e le altre scelte progettuali rilevanti.

### 2.0 Panoramica del funzionamento

Prima di entrare nel dettaglio, descrivo a grandi linee come funziona il gioco dall'avvio alla fine di una partita, così da avere un quadro d'insieme dei rapporti fra le classi.

All'avvio, il metodo `main` nella classe `JBriscola` crea la finestra principale e mostra la schermata del profilo (`ProfiloPanel`). Qui l'utente sceglie o crea un profilo e preme "Gioca". A quel punto la finestra crea un `GameController`, gli passa il profilo, e apre la schermata di gioco (`GiocoPanel`).

Il controller crea una nuova `Partita` con il giocatore umano e i tre giocatori artificiali, registra la vista (`GiocoPanel`) come *observer* della partita e la fa iniziare: la partita mescola il mazzo, scopre la briscola e distribuisce tre carte a ciascuno. Da quel momento il flusso di gioco è guidato dal controller: quando tocca a un giocatore artificiale, il controller gli fa scegliere una carta dopo un breve ritardo; quando tocca all'umano, attende che questi clicchi una carta della sua mano. Ogni volta che una carta viene giocata, la partita aggiorna il proprio stato e notifica la vista, che ridisegna il tavolo.

Quando tutti e quattro hanno giocato, la presa viene chiusa: la partita determina il vincitore della presa, gli assegna le carte, fa pescare una nuova carta a ciascun giocatore e prepara il giro successivo, con il vincitore che apre. Si procede così fino all'esaurimento delle carte; a quel punto la partita confronta i punteggi delle due squadre, il controller aggiorna e salva le statistiche del profilo, e la vista mostra l'esito e torna al menu. Nelle sottosezioni seguenti entro nel dettaglio di ciascuna di queste parti.

### 2.1 Gestione del profilo utente

Per la gestione del profilo utente ho adottato un approccio basato su classi e oggetti, in modo da separare con chiarezza i dati dell'utente dal resto della logica di gioco. Il profilo è rappresentato dalla classe `Profilo`, che contiene il nickname, il nome del file dell'avatar e le statistiche delle partite, ovvero il numero di partite giocate, vinte e perse. La classe espone i metodi `registraVittoria()` e `registraSconfitta()`, che aggiornano i contatori a fine partita.

La gestione di più profili e la loro persistenza sono affidate alla classe `GestoreProfili`. Per memorizzare i dati ho scelto un file di testo in formato *properties* (`profili.properties`), invece della serializzazione binaria o di una libreria JSON esterna. Questa scelta è motivata dalla volontà di mantenere il progetto semplice e privo di dipendenze: il formato properties è leggibile, e si gestisce con le sole classi standard di Java (`java.util.Properties`). Nel file vengono salvati, per ogni profilo, il nickname, l'avatar e le tre statistiche; all'avvio del programma i profili vengono ricaricati dal file, in modo che le statistiche **sopravvivano alla chiusura del gioco**, come richiesto dalla specifica.

L'interfaccia per la gestione del profilo è realizzata dalla classe `ProfiloPanel`. Questa schermata mostra il nickname, le statistiche e l'avatar del profilo selezionato, e permette di crearne uno nuovo. Per arricchire l'esperienza, l'avatar non viene inserito come testo ma scelto tra alcune immagini predefinite, mostrate come bottoni cliccabili: l'avatar selezionato viene evidenziato con un bordo e salvato nel profilo. Quando si seleziona un profilo dall'elenco, la sua immagine viene mostrata accanto alle statistiche.

*(Figura: schermata di gestione del profilo utente.)*

### 2.2 Gestione di una partita completa

Ho scelto di adottare un'architettura Model-View-Controller (MVC) per gestire in modo ordinato lo svolgimento delle partite (si veda la Sezione 3). La classe `Partita` rappresenta il cuore del modello di gioco: si occupa di inizializzare e mescolare il mazzo, scoprire la briscola, distribuire le carte, coordinare i turni dei quattro giocatori, risolvere le prese e conteggiare i punti finali delle due squadre.

I giocatori sono modellati da una classe astratta `Giocatore`, che contiene gli elementi comuni a tutti: il nome, la mano di carte e le carte vinte durante le prese. Da questa classe derivano due sottoclassi, `GiocatoreUmano` e `GiocatoreAI`. La classe astratta dichiara il metodo `scegliCarta`, che le due sottoclassi implementano in modo diverso: il giocatore umano sceglie la carta interagendo con l'interfaccia, mentre il giocatore artificiale decide autonomamente.

L'intelligenza artificiale è stata progettata con una strategia semplice, a regole base, adeguata al livello del progetto. Quando l'AI apre il giro, gioca la carta che vale meno punti, per non sprecare i carichi. Quando invece risponde, cerca la carta più economica con cui riuscirebbe a vincere la presa: se può vincere e sul tavolo sono già presenti dei punti, gioca quella carta per aggiudicarsi la presa, altrimenti scarta la carta più bassa. Per simulare l'esito di una giocata, l'AI riusa la stessa logica del tavolo, in modo da rispettare esattamente le regole della Briscola.

La presa in corso è rappresentata dalla classe `Tavolo`, che memorizza le carte giocate nel giro insieme al giocatore che le ha giocate (tramite la classe interna `Giocata`) e calcola il vincitore della presa secondo le regole del gioco. Il criterio con cui il `Tavolo` stabilisce il vincitore è il seguente: si parte dalla prima carta giocata e la si confronta con le successive; una carta ne batte un'altra se è briscola e l'altra no, oppure, a parità di condizione (entrambe briscola o entrambe dello stesso seme di apertura), se ha una forza maggiore. Una carta giocata di un seme diverso da quello di apertura e che non sia briscola non può vincere. Per distinguere la "forza" dal "valore in punti" — dato che, ad esempio, il Tre vale dieci punti ma è meno forte dell'Asso — la classe `Carta` espone due metodi separati, `getPunti()` e `getForza()`. La gestione delle squadre è affidata alla classe `Squadra`, che somma i punti delle carte vinte dai due compagni.

Una scelta progettuale importante riguarda il modo in cui far procedere la partita in maniera visibile. Le mosse dei giocatori artificiali non avvengono tutte insieme, ma sono scandite da un `javax.swing.Timer` con un piccolo ritardo, così che l'utente possa seguire il gioco. Ho preferito il Timer di Swing all'uso dei thread perché esegue l'azione direttamente sul thread della grafica (l'Event Dispatch Thread), evitando i problemi di concorrenza che si avrebbero aggiornando i componenti Swing da un thread separato. Il controller coordina il flusso con un unico metodo che, a ogni passo, decide se chiudere la presa (dopo aver lasciato le quattro carte visibili per un attimo), far giocare un'AI, oppure attendere il click del giocatore umano:

```
private void prosegui() {
    if (partita.tavoloPieno()) {
        Timer t = new Timer(RITARDO_PRESA, e -> {
            ((Timer) e.getSource()).stop();
            partita.chiudiPresa();
            if (partita.isFinita()) finePartita();
            else prosegui();
        });
        t.setRepeats(false);
        t.start();
        return;
    }
    if (partita.giocatoreDiTurno() == umano) return; // aspetto il click
    // altrimenti gioca un'AI dopo un piccolo ritardo, poi richiama prosegui()
}
```

### 2.3 Interfaccia grafica e riproduzione audio

L'interfaccia grafica di *JBriscola* è stata sviluppata con la libreria **Java Swing**. La finestra principale è la classe `JBriscola`, che contiene il metodo `main` del gioco come richiesto dalla consegna, e utilizza un `CardLayout` per passare dalla schermata del profilo a quella di gioco.

La schermata di gioco, realizzata dalla classe `GiocoPanel`, mostra la briscola, il punteggio delle due squadre, le carte giocate sul tavolo e la mano del giocatore umano. Le carte della mano sono cliccabili e, quando è il turno del giocatore, permettono di giocare la carta scelta. Per rendere il gioco più leggibile, ogni carta sul tavolo riporta il nome di chi l'ha giocata e un bordo colorato (verde per la propria squadra, rosso per gli avversari), e sotto ogni carta è indicato il suo nome, ad esempio "5 di denari".

Il caricamento e il ridimensionamento delle immagini delle carte sono gestiti dalla classe di utilità `Immagini`, che mantiene una cache per non rileggere lo stesso file più volte. Le carte vengono caricate da file e ridotte a una dimensione adatta al tavolo; se un'immagine non fosse disponibile, la classe `CartaPanel` disegna comunque la carta come un rettangolo con il valore e il seme, così che il gioco rimanga utilizzabile.

L'estetica è stata mantenuta volutamente semplice, con pochi colori e layout Swing essenziali, adatta al livello di un progetto d'esame piuttosto che a un prodotto curato dal punto di vista grafico.

Per la riproduzione audio ho realizzato la classe `AudioManager`, sul modello dell'esempio riportato in appendice alla consegna. La classe è un singleton e riproduce i sample tramite `Clip` di Java Sound. I suoni associati agli eventi del gioco sono quello della carta giocata, della presa chiusa, della vittoria e della sconfitta. Se un file audio non è presente, il metodo di riproduzione semplicemente non fa nulla, in modo che il gioco funzioni anche senza i suoni. I file audio, scaricati in formato mp3, sono stati convertiti in formato wav, dal momento che Java Sound non è in grado di riprodurre direttamente gli mp3.

*(Figura: schermata di gioco con il tavolo, la mano e i punteggi.)*

### 2.4 Animazioni ed effetti

Per soddisfare la specifica sulle animazioni e gli effetti, ho aggiunto alcuni effetti semplici, gestiti nella classe `CartaPanel`. Il principio di fondo è che un'animazione si ottiene ridisegnando ripetutamente lo stesso componente cambiando ogni volta un valore, scandendo i passaggi con un `javax.swing.Timer`: a ogni "tick" aggiorno il valore e chiamo `repaint()`, e quando il valore raggiunge il massimo fermo il timer.

Il primo effetto è il *fade*: la trasparenza della carta (un campo `alpha` che va da 0 a 1) viene animata applicando un `AlphaComposite` nel metodo `paintComponent`. Il secondo effetto è lo *scaling*: la dimensione (un campo `scala`) viene modificata con `Graphics2D.scale`, avendo cura di centrare la trasformazione sulla carta in modo che cresca restando al centro. Combinando i due effetti, la carta appena giocata compare con un effetto di "pop-in" (appare in dissolvenza ingrandendosi), mentre le carte nella mano del giocatore si ingrandiscono leggermente al passaggio del mouse, fornendo un piccolo riscontro visivo su quale carta si sta per giocare.

---

## 3. Architettura MVC e design pattern

Durante lo sviluppo di *JBriscola* ho applicato diversi design pattern allo scopo di migliorare la struttura del codice e la separazione delle responsabilità. In particolare ho adottato il pattern MVC e il pattern Observer/Observable, richiesti esplicitamente dalle specifiche come scelta di progetto.

### 3.1 Model-View-Controller

Ho organizzato il codice in package che rispecchiano l'architettura MVC. Nel **model** ho inserito le classi che si occupano della logica e dei dati di gioco: `Carta`, `Mazzo`, `Seme`, `Giocatore` con le sue sottoclassi `GiocatoreUmano` e `GiocatoreAI`, `Tavolo`, `Squadra`, `Partita`, `Evento`, oltre a `Profilo` e `GestoreProfili` per il profilo utente. La **view** è composta dalle classi che presentano le informazioni all'utente: `JBriscola`, `ProfiloPanel`, `GiocoPanel`, `CartaPanel` e la classe di utilità `Immagini`. Il **controller**, con le classi `GameController` e `AudioManager`, gestisce la comunicazione fra modello e vista, gli eventi dell'utente e il flusso della partita.

Questa suddivisione garantisce una chiara separazione delle responsabilità: la logica di gioco è indipendente dall'interfaccia grafica, tanto che sarebbe possibile modificare la GUI senza intervenire sul model.

*(Figura: illustrazione della divisione MVC in JBriscola.)*

### 3.2 Observer/Observable

Per gestire le notifiche dal modello alla vista ho utilizzato il pattern Observer/Observable. Poiché la classe `java.util.Observable` è deprecata a partire da Java 9, ho preferito implementare il pattern manualmente, in un apposito package `observer`. L'interfaccia `Observer` dichiara il metodo `update`, mentre la classe astratta `Observable` mantiene la lista degli osservatori e mette a disposizione i metodi per registrarli e per notificarli:

```
public abstract class Observable {
    private final List<Observer> observers = new ArrayList<>();
    public void addObserver(Observer o) { ... }
    protected void notifyObservers(Object arg) {
        for (Observer o : new ArrayList<>(observers))
            o.update(this, arg);
    }
}
```

Nel gioco, la classe `Partita` estende `Observable`, mentre `GiocoPanel` implementa `Observer` e si registra sulla partita. Quando avviene un evento rilevante — una carta giocata, una presa chiusa, la fine della partita — la partita notifica la vista passando un valore dell'enum `Evento`, e la vista si aggiorna di conseguenza. In questo modo il modello non conosce la vista, ma riesce comunque ad avvisarla quando il suo stato cambia, ottenendo una comunicazione reattiva e mantenendo le due componenti disaccoppiate. Dato che le notifiche possono arrivare dal Timer delle AI, nella vista gli aggiornamenti vengono eseguiti tramite `SwingUtilities.invokeLater`, per garantire che la grafica sia modificata sul thread corretto.

### 3.3 Altri design pattern

Oltre a MVC e Observer, ho adottato il pattern **Singleton** per la classe `AudioManager`: ha senso che esista una sola istanza che gestisce l'audio per tutto il programma, accessibile da qualunque punto del codice tramite `getInstance()`. Ho inoltre sfruttato un semplice **template method** nella gerarchia dei giocatori: la classe astratta `Giocatore` definisce il comportamento comune (gestione della mano e delle carte vinte) e lascia alle sottoclassi l'implementazione del metodo `scegliCarta`, che varia tra giocatore umano e artificiale.

---

## 4. Utilizzo degli Stream

Durante lo sviluppo ho sfruttato gli `Stream<T>` di Java per rendere il codice più compatto e leggibile in diverse operazioni su collezioni.

Un primo esempio si trova nella classe `Mazzo`, dove la creazione delle quaranta carte avviene combinando ogni seme con i valori da 1 a 10 tramite uno stream con `flatMap`, invece che con due cicli annidati:

```
carte = Stream.of(Seme.values())
        .flatMap(s -> Stream.iterate(1, v -> v + 1).limit(10)
                            .map(v -> new Carta(s, v)))
        .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
```

Nella classe `Squadra`, il metodo `getPunti()` calcola il punteggio della squadra sommando i punti di tutte le carte vinte dai due compagni, usando `flatMap` per unire le due liste e `mapToInt(...).sum()` per la somma. Nella classe `GiocatoreAI`, gli stream sono impiegati per le decisioni di gioco: con `filter` e `min` individuo la carta più bassa in mano oppure la carta più economica con cui poter vincere la presa. Nella classe `Tavolo` uso `map` per estrarre le sole carte dalle giocate, operazione comoda sia per l'AI sia per la vista.

Anche la gestione dei profili fa uso degli stream: in `GestoreProfili` cerco un profilo per nickname con `filter` seguito da `findFirst`, e costruisco l'elenco dei nickname da salvare con `map`. Infine, nella classe `Immagini`, ottengo la lista dei file avatar disponibili nella cartella applicando uno stream sull'elenco dei file. In tutti questi casi l'uso degli stream ha reso il codice più chiaro ed espressivo rispetto ai cicli tradizionali.

---

## 5. Note progettuali e di sviluppo

Il progetto non fa uso di dipendenze esterne: sono state impiegate esclusivamente le librerie standard di Java e Swing, in linea con l'obiettivo di mantenere il codice semplice e facilmente compilabile. La versione di Java utilizzata è la 17.

Le risorse grafiche e sonore provengono da fonti pubbliche, le cui licenze sono indicate nei file `CREDITI.txt` all'interno delle rispettive cartelle. Le immagini delle carte appartengono al mazzo *bresciane* del repository pubblico [Italian-decks](https://github.com/mhamilt/Italian-decks) (licenza GPL-3.0), del quale ho utilizzato i valori da 1 a 10 di ciascun seme; i sample audio provengono da Pixabay e le immagini degli avatar da uiFaces.

La documentazione del codice è stata generata con **Javadoc**, a partire dai commenti `/** ... */` presenti sopra le classi e i metodi principali, ed è contenuta nella cartella `doc/` all'interno del progetto Eclipse.

---

## 6. Conclusioni

Il progetto *JBriscola* rappresenta il risultato del lavoro svolto nell'implementazione di un gioco di carte interattivo completo. Le principali funzionalità realizzate e le scelte progettuali affrontate hanno permesso di ottenere un'applicazione funzionante e organizzata.

Tra le caratteristiche principali del gioco vi sono la gestione del profilo utente, che consente di personalizzare il nickname e l'avatar e di tenere traccia delle statistiche delle partite, e la gestione di una partita completa di Briscola a squadre contro tre giocatori artificiali. L'adozione del pattern MVC ha garantito una struttura chiara e modulare del codice, facilitando la gestione delle interazioni tra modello, vista e controller, mentre l'implementazione del pattern Observer/Observable ha permesso una comunicazione reattiva fra il modello e l'interfaccia. L'uso degli stream ha contribuito a rendere il codice più leggibile, e l'aggiunta di audio e animazioni ha completato l'esperienza di gioco.

Durante lo sviluppo ho affrontato alcune difficoltà tecniche, come la corretta sincronizzazione tra la logica della partita e l'aggiornamento dell'interfaccia, risolta scandendo le mosse dei giocatori artificiali con un timer di Swing e gestendo gli aggiornamenti grafici sul thread corretto. Ogni difficoltà è stata un'occasione per approfondire il funzionamento di Swing e dei pattern adottati. Nel complesso, il progetto mi ha permesso di mettere in pratica i concetti studiati nel corso e di sperimentare in modo concreto la progettazione e l'implementazione di un'applicazione software completa.
