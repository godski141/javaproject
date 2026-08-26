package jbriscola.controller;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import jbriscola.model.Carta;
import jbriscola.model.Giocatore;
import jbriscola.model.GiocatoreAI;
import jbriscola.model.GiocatoreUmano;
import jbriscola.model.Partita;
import jbriscola.model.Profilo;
import jbriscola.model.Squadra;
import jbriscola.observer.Observer;

/**
 * Collega la partita (model) alla GUI. Gestisce il turno del giocatore umano
 * e fa giocare le AI una alla volta con un piccolo ritardo, cosi si vede la
 * partita andare avanti.
 */
public class GameController {

	private Partita partita;
	private GiocatoreUmano umano;
	private final Profilo profilo;
	private final jbriscola.model.GestoreProfili gestore;

	//ritardo fra una giocata AI e l'altra, in millisecondi
	private static final int RITARDO_AI = 800;
	//pausa per lasciare visibili le 4 carte prima di chiudere la presa
	private static final int RITARDO_PRESA = 1200;

	public GameController(Profilo profilo, jbriscola.model.GestoreProfili gestore) {
		this.profilo = profilo;
		this.gestore = gestore;
	}

	//prepara una nuova partita; la view passa se stessa come observer
	public void nuovaPartita(Observer view) {
		umano = new GiocatoreUmano(profilo.getNickname());
		List<GiocatoreAI> bot = new ArrayList<>();
		bot.add(new GiocatoreAI("Avversario 1"));
		bot.add(new GiocatoreAI("Compagno"));
		bot.add(new GiocatoreAI("Avversario 2"));

		partita = new Partita(umano, bot);
		partita.addObserver(view);
		partita.inizia();

		//se non tocca all'umano, fai partire le AI
		prosegui();
	}

	public Partita getPartita() {
		return partita;
	}

	public GiocatoreUmano getUmano() {
		return umano;
	}

	//chiamato dalla view quando l'utente clicca una carta della sua mano
	public void giocaUmano(Carta c) {
		if (partita.giocatoreDiTurno() != umano)
			return; //non e il tuo turno
		if (!umano.getMano().contains(c))
			return;
		partita.giocaCarta(c);
		AudioManager.getInstance().play("carta.wav");
		prosegui();
	}

	//decide il passo successivo: chiudere la presa, far giocare un'AI, o aspettare
	private void prosegui() {
		//presa completa: lascio le 4 carte a video, poi chiudo dopo una pausa
		if (partita.tavoloPieno()) {
			Timer t = new Timer(RITARDO_PRESA, e -> {
				((Timer) e.getSource()).stop();
				partita.chiudiPresa();
				AudioManager.getInstance().play("presa.wav");
				if (partita.isFinita())
					finePartita();
				else
					prosegui();
			});
			t.setRepeats(false);
			t.start();
			return;
		}

		if (partita.isFinita()) {
			finePartita();
			return;
		}

		//tocca all'umano: aspetto il suo click
		if (partita.giocatoreDiTurno() == umano)
			return;

		//tocca a un'AI: gioca dopo un piccolo ritardo, poi richiamo prosegui
		Timer t = new Timer(RITARDO_AI, e -> {
			((Timer) e.getSource()).stop();
			Giocatore g = partita.giocatoreDiTurno();
			Carta scelta = g.scegliCarta(partita.getTavolo(), partita.getBriscola());
			if (scelta == null && g.haCarte())
				scelta = g.getMano().get(0);
			if (scelta != null) {
				partita.giocaCarta(scelta);
				AudioManager.getInstance().play("carta.wav");
			}
			prosegui();
		});
		t.setRepeats(false);
		t.start();
	}

	//aggiorna le statistiche del profilo e salva su file
	private void finePartita() {
		Squadra vincitrice = partita.vincitrice();
		if (vincitrice != null && vincitrice.contiene(umano)) {
			profilo.registraVittoria();
			AudioManager.getInstance().play("vittoria.wav");
		} else if (vincitrice != null) {
			profilo.registraSconfitta();
			AudioManager.getInstance().play("sconfitta.wav");
		}
		//in caso di pareggio non tocco le statistiche
		gestore.salva();
	}
}
