# JBriscola - Relazione di progetto

Metodologie di Programmazione II, a.a. 2025/2026
Università degli Studi di Roma "La Sapienza"
Corso di Laurea in Informatica

---

- Nome e cognome: Patrik Robert Perkowski
- Numero di matricola: 2055407
- Corso: Metodologie di Programmazione II, modalità presenza canale M-Z

---

## 1. Introduzione

Questa relazione parla del progetto JBriscola, che ho fatto per l'esame di Metodologie di Programmazione II. Ho provato a mettere in pratica le cose viste nel corso facendo un gioco di carte che rispetta le specifiche date, cercando di tenere il codice organizzato con MVC e gli altri pattern richiesti.

### 1.1 Informazioni personali

Sono Patrik Robert Perkowski, matricola 2055407, iscritto al corso di Metodologie di Programmazione II in modalità presenza M-Z. Qui di seguito spiego come ho fatto JBriscola: le cose che ho deciso di fare, i pattern usati, dove ho usato gli stream e altre cose sullo sviluppo. Non è stato tutto facile, soprattutto all'inizio non capivo bene come far comunicare le varie classi tra loro, ma andando avanti e guardando un po' di esempi ho capito come muovermi.

### 1.2 Obiettivo del progetto

L'obiettivo di JBriscola è fare un gioco di carte dove un giocatore umano gioca contro dei giocatori artificiali una partita completa di Briscola. Il gioco gestisce anche il profilo dell'utente, con nickname, avatar e le statistiche delle partite giocate, vinte e perse. Ho cercato di fare un gioco che funzioni bene dall'inizio alla fine, tenendo il codice diviso secondo il pattern MVC.

### 1.3 Il gioco della Briscola

La Briscola è un gioco di carte italiano. Per il progetto ho fatto la variante a quattro giocatori, due contro due a squadre: il giocatore umano fa coppia con un giocatore artificiale contro gli altri due giocatori artificiali. I punti delle carte prese si sommano per squadra e vince chi supera i 60 punti su 120 totali.

Le regole che ho seguito sono queste. Si gioca con un mazzo di quaranta carte italiane, divise in quattro semi (bastoni, coppe, denari, spade) con valori da 1 a 10. All'inizio si scopre la briscola guardando l'ultima carta del mazzo, cioè il seme che vale di più in quella partita. Ogni giocatore tiene tre carte in mano e dopo ogni presa ne pesca una nuova, fino a quando il mazzo finisce. In ogni presa vince chi gioca la briscola più alta, oppure, se non ci sono briscole, la carta più alta del seme di apertura. La forza delle carte segue l'ordine della Briscola (Asso, Tre, Re, Cavallo, Fante, poi 7 6 5 4 2), che è diverso dal valore in punti (Asso 11, Tre 10, Re 4, Cavallo 3, Fante 2, le altre 0 punti).

---

## 2. Decisioni di progettazione

In questa parte descrivo come ho organizzato il codice per ogni specifica: profilo, partite, interfaccia grafica, audio, animazioni, pattern e altre cose.

### 2.0 Panoramica del funzionamento

Prima di andare nel dettaglio provo a spiegare in generale come funziona il gioco dall'avvio alla fine di una partita, così si capisce come sono collegate le classi.

All'avvio il metodo main nella classe JBriscola apre la finestra e mostra la schermata del profilo (ProfiloPanel). Lì l'utente sceglie o crea un profilo e preme "Gioca". A quel punto si crea un GameController, gli passa il profilo, e si apre la schermata di gioco (GiocoPanel).

Il controller crea una Partita con l'umano e i tre giocatori artificiali, registra la vista come observer e la fa partire: la partita mescola il mazzo, scopre la briscola e dà tre carte a testa. Da lì il controller decide cosa succede: se tocca a un'ai le fa scegliere una carta dopo un attimo di ritardo, se tocca all'umano aspetta che clicchi una carta della sua mano. Ogni volta che si gioca una carta la partita cambia stato e avvisa la vista, che ridisegna il tavolo.

Quando tutti e quattro hanno giocato la presa si chiude: si stabilisce chi vince, gli si danno le carte, tutti pescano una carta nuova e si prepara il giro dopo con il vincitore che apre. Si va avanti così fino a che le carte finiscono, poi si guarda chi ha più punti tra le due squadre, il controller salva le statistiche del profilo e la vista fa vedere il risultato tornando al menu. Nelle parti dopo entro più nel dettaglio.

### 2.1 Gestione del profilo utente

Per il profilo ho fatto una classe apposta, Profilo, che tiene nickname, il nome del file dell'avatar e le statistiche (partite giocate, vinte, perse). Ha due metodi, registraVittoria() e registraSconfitta(), che aggiornano i numeri quando finisce una partita.

Per tenere e salvare più profili ho fatto la classe GestoreProfili, che li salva in un file di testo chiamato profili.properties. Ho usato questo formato perché si gestisce facile con la classe Properties di java, senza dover scrivere altro codice per leggere e scrivere file. Per ogni profilo salvo nickname, avatar e le tre statistiche, e quando riapro il gioco li ricarico dal file, così le statistiche restano anche dopo aver chiuso tutto, come chiede la specifica.

La schermata per il profilo è la classe ProfiloPanel. Fa vedere nickname, statistiche e avatar del profilo scelto, e fa scegliere o creare un profilo nuovo. L'avatar si sceglie tra alcune immagini che si vedono come bottoni cliccabili, quello scelto ha un bordo colorato e viene salvato nel profilo. Cambiando profilo dall'elenco cambiano anche immagine e statistiche mostrate.

### 2.2 Gestione di una partita completa

Per le partite ho usato MVC (ne parlo meglio nella sezione 3). La classe Partita è il centro di tutto: mescola il mazzo, scopre la briscola, dà le carte, gestisce i turni dei quattro giocatori, chiude le prese e conta i punti finali.

I giocatori sono rappresentati da una classe astratta Giocatore, che tiene le cose in comune tra tutti: nome, mano di carte e le carte vinte. Da questa classe derivano GiocatoreUmano e GiocatoreAI, che implementano il metodo scegliCarta in modo diverso: l'umano la sceglie tramite l'interfaccia, l'ai da sola.

Per l'intelligenza artificiale ho fatto una logica abbastanza semplice, con delle regole base. Se l'ai apre il giro gioca la carta che vale meno punti. Se invece deve rispondere, guarda se può vincere la presa spendendo poco, e se ci sono già punti sul tavolo gioca quella carta per prendere, altrimenti scarta la carta più bassa. Per capire se una carta vince, l'ai riusa la stessa logica che uso nel tavolo per stabilire chi prende, così seguo le regole vere della Briscola e non una versione mia sbagliata.

La presa che si sta giocando è rappresentata dalla classe Tavolo, che tiene le carte giocate nel giro insieme a chi le ha giocate (uso una classe interna, Giocata) e calcola chi vince secondo le regole. In pratica: parto dalla prima carta giocata e la confronto con le altre una alla volta, una carta ne batte un'altra se è briscola e l'altra no, oppure se sono dello stesso seme e ha più forza. Una carta di un seme diverso da quello di apertura, se non è briscola, non vince mai. Per non confondere la forza con i punti (il Tre vale 10 punti ma è più debole dell'Asso) ho fatto due metodi separati nella classe Carta, getPunti() e getForza(). Le squadre sono gestite dalla classe Squadra, che somma i punti delle carte vinte dai due compagni.

Una cosa a cui ho pensato un po' è come far vedere la partita che va avanti passo passo, senza far apparire tutte le mosse insieme. Per questo le mosse delle ai escono una alla volta con un piccolo ritardo, usando un Timer di Swing. Avevo provato a pensare anche ad altri modi per fare il ritardo, ma cercando in giro ho visto che per Swing di solito si consiglia il Timer perché fa tutto sullo stesso thread della grafica e così non dà problemi strani nel disegnare i componenti. Il controller ha un metodo che ad ogni passo decide se chiudere la presa (aspettando un attimo per far vedere le quattro carte), far giocare un'ai, oppure aspettare che clicchi l'umano:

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

### 2.3 Interfaccia grafica e riproduzione audio

L'interfaccia di JBriscola l'ho fatta con Java Swing. La finestra principale è la classe JBriscola, che ha il metodo main come chiede la consegna, e usa un CardLayout per passare dalla schermata del profilo a quella di gioco.

La schermata di gioco, GiocoPanel, fa vedere la briscola, il punteggio delle due squadre, le carte sul tavolo e la mano dell'umano. Le carte della mano si possono cliccare quando è il proprio turno per giocarle. Per farlo capire meglio ho messo sopra ogni carta sul tavolo il nome di chi l'ha giocata con un bordo colorato (verde per la propria squadra, rosso per gli avversari) e sotto il nome della carta, tipo "5 di denari".

Per caricare e ridimensionare le immagini delle carte ho fatto la classe Immagini, che tiene una cache così non deve rileggere ogni volta lo stesso file da disco. Le carte si caricano da file e si ridimensionano alla misura giusta; se un'immagine non c'è, CartaPanel disegna comunque un rettangolo con scritto sopra valore e seme, così il gioco funziona lo stesso anche senza immagini.

Ho tenuto la grafica abbastanza semplice, pochi colori e layout base di Swing, più adatta a un progetto di esame che a qualcosa di curato graficamente.

Per l'audio ho fatto la classe AudioManager, seguendo il modello dato nella consegna. È un singleton e riproduce i suoni con la classe Clip di Java Sound. I suoni sono legati a: carta giocata, presa chiusa, vittoria e sconfitta. Se manca il file audio il metodo non fa niente, così il gioco va avanti anche senza suoni. I file li ho trovati in mp3 e li ho convertiti in wav perché Java Sound da solo non riesce a leggere gli mp3.

### 2.4 Animazioni ed effetti

Per la parte di animazioni ho aggiunto un paio di effetti semplici nella classe CartaPanel. L'idea di base, che ho capito facendo qualche prova, è che un'animazione si fa ridisegnando lo stesso componente tante volte cambiando un po' un valore ogni volta, con un Timer che scandisce i passaggi: ad ogni tick cambio il valore e chiamo repaint(), e quando arrivo al massimo fermo il timer.

Il primo effetto è il fade: la trasparenza della carta (un valore alpha da 0 a 1) cambia piano piano usando un AlphaComposite dentro paintComponent. Il secondo è lo scaling: la dimensione (un valore scala) cambia con Graphics2D.scale, centrando la trasformazione sulla carta così cresce restando al centro e non si sposta. Mettendo insieme i due effetti la carta appena giocata appare con un "pop-in", cioè compare in dissolvenza ingrandendosi, mentre le carte della mano si ingrandiscono un pochino quando ci passi sopra con il mouse.

---

## 3. Architettura MVC e design pattern

Nello sviluppo di JBriscola ho usato dei design pattern per tenere il codice più organizzato. In particolare ho fatto MVC e Observer/Observable, che sono richiesti dalle specifiche.

### 3.1 Model-View-Controller

Ho diviso il codice in package secondo MVC. Nel model ci sono le classi con la logica e i dati del gioco: Carta, Mazzo, Seme, Giocatore con le sue sottoclassi GiocatoreUmano e GiocatoreAI, Tavolo, Squadra, Partita, Evento, e anche Profilo e GestoreProfili per il profilo utente. Nella view ci sono le classi che mostrano le cose all'utente: JBriscola, ProfiloPanel, GiocoPanel, CartaPanel e la classe Immagini. Nel controller, con GameController e AudioManager, sta la parte che collega model e view e gestisce gli eventi e il flusso della partita.

Facendo così la logica del gioco resta separata dalla grafica, quindi si potrebbe cambiare l'interfaccia senza dover toccare il model.

### 3.2 Observer/Observable

Per far arrivare le notifiche dal model alla view ho usato Observer/Observable. In java c'è già una classe Observable ma ho visto che è deprecata da un po' di versioni, quindi ho fatto io una versione semplice in un package a parte chiamato observer. L'interfaccia Observer ha il metodo update, mentre la classe astratta Observable tiene la lista degli osservatori e ha i metodi per registrarli e avvisarli:

public abstract class Observable {
    private final List<Observer> observers = new ArrayList<>();
    public void addObserver(Observer o) { ... }
    protected void notifyObservers(Object arg) {
        for (Observer o : new ArrayList<>(observers))
            o.update(this, arg);
    }
}

Nel gioco la classe Partita estende Observable, mentre GiocoPanel implementa Observer e si registra sulla partita. Quando succede qualcosa (una carta giocata, una presa chiusa, la partita finita) la partita avvisa la view passando un valore dell'enum Evento, e la view si aggiorna di conseguenza. Così il model non deve sapere niente della view, ma riesce comunque ad avvisarla. Siccome alcune notifiche arrivano dal Timer delle ai, nella view faccio gli aggiornamenti dentro SwingUtilities.invokeLater, così sono sicuro che la grafica si aggiorna sul thread giusto (questa cosa l'ho capita leggendo un po' di guide su Swing, all'inizio non mi tornava perché a volte il gioco si bloccava).

### 3.3 Altri design pattern

Oltre a MVC e Observer ho usato anche il pattern Singleton per la classe AudioManager, perché ha senso avere una sola istanza che gestisce l'audio per tutto il gioco, presa con getInstance(). Nella gerarchia dei giocatori ho fatto anche una cosa simile al template method: la classe astratta Giocatore fa le cose comuni (gestione della mano e delle carte vinte) e lascia alle sottoclassi solo il metodo scegliCarta, che cambia tra umano e ai.

---

## 4. Utilizzo degli Stream

Nel codice ho usato gli Stream di Java in diversi punti per lavorare sulle collezioni senza scrivere cicli for espliciti.

Un esempio è nella classe Squadra, dove getPunti() calcola il punteggio della squadra mettendo insieme le carte vinte dai due compagni con flatMap e sommando i punti con mapToInt(...).sum():

public int getPunti() {
    return List.of(primo, secondo).stream()
            .flatMap(g -> g.getCarteVinte().stream())
            .mapToInt(Carta::getPunti)
            .sum();
}

Nella classe GiocatoreAI uso gli stream per le decisioni di gioco: con filter e min trovo la carta più bassa in mano, o la carta più economica con cui potrei vincere la presa. Nella classe Tavolo uso map per prendere solo le carte dalle giocate.

Anche nella gestione dei profili uso gli stream: in GestoreProfili cerco un profilo per nickname con filter e findFirst, e faccio la lista dei nickname da salvare con map. Nella classe Immagini prendo la lista dei file avatar nella cartella con uno stream sui file. Devo dire che all'inizio con gli stream mi confondevo un po', soprattutto con flatMap, ma facendo qualche prova ho capito come usarli e alla fine il codice viene più corto rispetto a fare tutto con i cicli.

---

## 5. Note progettuali e di sviluppo

Il progetto non usa librerie esterne, solo quelle standard di Java e Swing, così resta semplice da compilare. Ho usato Java 17.

La documentazione del codice è fatta con Javadoc, partendo dai commenti /** ... */ sopra le classi e i metodi, e si trova nella cartella doc/ dentro il progetto Eclipse.

---

## 6. Conclusioni

JBriscola è il risultato del lavoro fatto per fare un gioco di carte completo. Le funzionalità che ho fatto e le scelte prese mi hanno portato a un'applicazione che funziona ed è abbastanza organizzata.

Tra le cose principali c'è la gestione del profilo, che fa personalizzare nickname e avatar e tiene le statistiche delle partite, e la gestione di una partita completa di Briscola a squadre contro tre giocatori artificiali. MVC mi ha aiutato a tenere il codice diviso bene tra model, view e controller, mentre Observer/Observable ha fatto comunicare model e view senza che il model sappia della view. Gli stream hanno reso il codice più corto, e l'audio con le animazioni hanno completato un po' l'esperienza di gioco.

Non è stato tutto semplice: la parte più difficile è stata far coincidere bene la logica della partita con l'aggiornamento della grafica, che all'inizio si bloccava o si aggiornava nell'ordine sbagliato, risolta poi con il timer di Swing e stando attento a fare gli aggiornamenti sul thread giusto. Anche capire bene come far comunicare model e view con Observer/Observable mi ha richiesto un po' di tentativi. Alla fine però sono riuscito a mettere insieme tutti i pezzi e a far funzionare il gioco dall'inizio alla fine, e devo dire che facendo questo progetto ho capito meglio tante cose viste solo a lezione.
