package jbriscola.model;

import java.util.ArrayList;
import java.util.List;
import jbriscola.observer.Observable;

/**
 * Il cuore del gioco: gestisce una partita 2 vs 2 di briscola.
 * Distribuisce le carte, tiene il giro dei turni, risolve le prese e conta
 * i punti. Estende Observable, quindi avvisa la view a ogni cambiamento.
 */
public class Partita extends Observable {

	private final List<Giocatore> giocatori; //in ordine di giro
	private final Squadra squadraA;
	private final Squadra squadraB;
	private final Mazzo mazzo;
	private final Tavolo tavolo;

	private Seme briscola;
	private Carta cartaBriscola; //la carta scoperta che fissa la briscola
	private int turno; //indice nel giro di chi deve giocare ora
	private Giocatore primoDiMano; //chi ha aperto la presa corrente

	/**
	 * Crea una partita 2 vs 2.
	 * @param umano il giocatore umano
	 * @param bot i tre giocatori artificiali
	 */
	public Partita(Giocatore umano, List<GiocatoreAI> bot) {
		//ordine al tavolo: umano, bot0, bot1, bot2
		giocatori = new ArrayList<>();
		giocatori.add(umano);
		giocatori.addAll(bot);

		//squadre a coppie alterne: 0 e 2 contro 1 e 3 (compagni seduti di fronte)
		squadraA = new Squadra("Noi", giocatori.get(0), giocatori.get(2));
		squadraB = new Squadra("Loro", giocatori.get(1), giocatori.get(3));

		mazzo = new Mazzo();
		tavolo = new Tavolo();
	}

	/**
	 * Prepara la partita: mescola il mazzo, scopre la briscola e distribuisce
	 * tre carte a ogni giocatore.
	 */
	public void inizia() {
		mazzo.mescola();
		//la briscola e l'ultima carta: la tengo da parte, verra pescata per ultima
		cartaBriscola = mazzo.pesca();
		briscola = cartaBriscola.getSeme();

		//3 carte a testa
		for (int i = 0; i < 3; i++)
			for (Giocatore g : giocatori)
				g.aggiungiInMano(mazzo.pesca());

		turno = 0;
		primoDiMano = giocatori.get(0);
		notifyObservers(Evento.PARTITA_INIZIATA);
	}

	public Giocatore giocatoreDiTurno() {
		return giocatori.get(turno);
	}

	/**
	 * Gioca una carta per il giocatore di turno e fa avanzare il giro.
	 * @param c la carta giocata
	 */
	public void giocaCarta(Carta c) {
		Giocatore g = giocatoreDiTurno();
		g.giocaCarta(c);
		tavolo.gioca(g, c);
		notifyObservers(Evento.CARTA_GIOCATA);

		//se non e ancora pieno passo il turno; se e pieno aspetto che il
		//controller chiuda la presa (cosi le 4 carte restano un attimo a video)
		if (tavolo.getGiocate().size() < giocatori.size())
			turno = (turno + 1) % giocatori.size();
	}

	//true quando tutti e quattro hanno giocato e la presa va chiusa
	public boolean tavoloPieno() {
		return tavolo.getGiocate().size() == giocatori.size();
	}

	/**
	 * Chiude la presa: assegna le carte al vincitore, fa pescare tutti e
	 * prepara il giro successivo.
	 */
	public void chiudiPresa() {
		Giocatore vincitore = tavolo.vincitore(briscola);
		vincitore.aggiungiCarteVinte(tavolo.raccogliCarte());
		tavolo.pulisci();
		notifyObservers(Evento.PRESA_CHIUSA);

		//chi vince apre il prossimo giro
		primoDiMano = vincitore;
		turno = giocatori.indexOf(vincitore);

		pesca();

		//se nessuno ha piu carte la partita e finita
		if (giocatori.stream().noneMatch(Giocatore::haCarte))
			notifyObservers(Evento.PARTITA_FINITA);
	}

	//ogni giocatore pesca una carta, partendo dal vincitore e seguendo il giro
	private void pesca() {
		if (mazzo.isVuoto() && cartaBriscola == null)
			return;
		int start = giocatori.indexOf(primoDiMano);
		for (int i = 0; i < giocatori.size(); i++) {
			Giocatore g = giocatori.get((start + i) % giocatori.size());
			Carta pescata = mazzo.pesca();
			if (pescata == null && cartaBriscola != null) {
				//il mazzo e finito: l'ultimo a pescare prende la briscola scoperta
				pescata = cartaBriscola;
				cartaBriscola = null;
			}
			g.aggiungiInMano(pescata);
		}
		notifyObservers(Evento.CARTE_PESCATE);
	}

	public Seme getBriscola() {
		return briscola;
	}

	public Carta getCartaBriscola() {
		return cartaBriscola;
	}

	public Tavolo getTavolo() {
		return tavolo;
	}

	public List<Giocatore> getGiocatori() {
		return giocatori;
	}

	public Squadra getSquadraA() {
		return squadraA;
	}

	public Squadra getSquadraB() {
		return squadraB;
	}

	public boolean isFinita() {
		return giocatori.stream().noneMatch(Giocatore::haCarte);
	}

	/**
	 * La squadra che ha vinto la partita.
	 * @return la squadra vincitrice, null se e pareggio (60 a 60)
	 */
	public Squadra vincitrice() {
		if (squadraA.getPunti() > squadraB.getPunti())
			return squadraA;
		if (squadraB.getPunti() > squadraA.getPunti())
			return squadraB;
		return null;
	}
}
