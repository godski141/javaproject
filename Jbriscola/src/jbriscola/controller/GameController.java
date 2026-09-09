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
 * collega la partita (model) alla gui
 * gestisce il turno dell'umano e fa giocare le ai una alla volta con un ritardo,
 * cosi si vede la partita andare avanti
 */
public class GameController {

	private Partita partita;
	private GiocatoreUmano umano;
	private final Profilo profilo;
	private final jbriscola.model.GestoreProfili gestore;

	// ritardo fra una giocata ai e l'altra, in ms
	private static final int RITARDO_AI = 800;
	//pausa per far vedere le 4 carte prima di chiudere la presa
	private static final int RITARDO_PRESA = 1200;

	private int mosseGiocate; //contatore, tenuto per debug

	public GameController(Profilo profilo, jbriscola.model.GestoreProfili gestore) {
		this.profilo = profilo;

		this.gestore = gestore;
	}

	//prepara la partita, la view si registra come observer
	public void nuovaPartita(Observer view) {
		umano = new GiocatoreUmano(profilo.getNickname());
		List<GiocatoreAI> bot = new ArrayList<>();
		bot.add(new GiocatoreAI("Avversario 1"));
		bot.add(new GiocatoreAI("Compagno"));
		bot.add(new GiocatoreAI("Avversario 2"));

		partita = new Partita(umano, bot);
		partita.addObserver(view);
		partita.inizia();

		//se non tocca all'umano fai partire le ai
		prosegui();
	}

	public Partita getPartita() {
		return partita;
	}

	public GiocatoreUmano getUmano() {
		return umano;
	}

	// chiamato dalla view quando clicco una carta della mano
	public void giocaUmano(Carta c) {
		if (partita.giocatoreDiTurno() != umano)
			return; //non tocca a te
		if (!umano.getMano().contains(c))
			return;

		partita.giocaCarta(c);
		AudioManager.getInstance().play("carta.wav");
		prosegui();
	}

	//decide cosa fare dopo: chiudere la presa, far giocare un'ai, o aspettare
	private void prosegui() {
		//presa piena, lascio le carte a video un attimo poi chiudo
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

		//tocca all'umano, aspetto il click
		if (partita.giocatoreDiTurno() == umano)
			return;

		//tocca a un'ai, gioca dopo un ritardo e poi richiamo prosegui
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
				System.out.println(g.getNome() + " gioca " + scelta + " (mossa " + mosseGiocate + ")");
			}
			prosegui();
		});
		t.setRepeats(false);
		t.start();
	}

	//aggiorna le statistiche e salva
	private void finePartita() {
		Squadra vincitrice = partita.vincitrice();
		if (vincitrice != null && vincitrice.contiene(umano)) {
			profilo.registraVittoria();
			AudioManager.getInstance().play("vittoria.wav");
		} else if (vincitrice != null) {
			profilo.registraSconfitta();
			AudioManager.getInstance().play("sconfitta.wav");
		}
		//pareggio, non tocco niente

		gestore.salva();
	}
}
