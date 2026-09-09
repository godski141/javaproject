package jbriscola.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * tavolo della presa in corso, carte giocate in ordine con chi le ha messe
 */
public class Tavolo {

	//una giocata = un giocatore + la carta che ha messo
	public static class Giocata {
		private final Giocatore giocatore;
		private final Carta carta;

		public Giocata(Giocatore giocatore, Carta carta) {
			this.giocatore = giocatore;
			this.carta = carta;
		}

		public Giocatore getGiocatore() {
			return giocatore;
		}

		public Carta getCarta() {
			return carta;
		}
	}

	private final List<Giocata> giocate;

	public Tavolo() {
		giocate = new ArrayList<>();
	}

	public void gioca(Giocatore g, Carta c) {
		giocate.add(new Giocata(g, c));
	}

	public List<Giocata> getGiocate() {
		return giocate;
	}

	//solo le carte sul tavolo, comodo per l'ai
	public List<Carta> getCarte() {
		return giocate.stream().map(Giocata::getCarta).collect(Collectors.toList());
	}

	//seme della prima carta giocata, quello da seguire
	public Seme getSemeApertura() {
		if (giocate.isEmpty())
			return null;
		return giocate.get(0).getCarta().getSeme();
	}

	public boolean isVuoto() {
		return giocate.isEmpty();
	}

	//svuota il tavolo per la presa dopo
	public void pulisci() {
		giocate.clear();
	}

	//carte della presa, da dare al vincitore
	public List<Carta> raccogliCarte() {
		return giocate.stream().map(Giocata::getCarta).collect(Collectors.toList());
	}

	/**
	 * chi vince la presa secondo le regole della briscola
	 * @param briscola seme di briscola della partita
	 * @return giocatore che vince la presa, null se il tavolo è vuoto
	 */
	public Giocatore vincitore(Seme briscola) {
		if (giocate.isEmpty())
			return null;

		Giocata migliore = giocate.get(0);
		for (int i = 1; i < giocate.size(); i++) {
			Giocata sfidante = giocate.get(i);
			if (batte(sfidante.getCarta(), migliore.getCarta(), briscola))
				migliore = sfidante;
		}

		return migliore.getGiocatore();
	}

	//a batte b? guardo briscola e seme di apertura
	private boolean batte(Carta a, Carta b, Seme briscola) {
		boolean aBriscola = a.getSeme() == briscola;
		boolean bBriscola = b.getSeme() == briscola;

		if (aBriscola && !bBriscola)
			return true;
		if (!aBriscola && bBriscola)
			return false;
		//stesso seme (entrambe briscola o nessuna), vince chi ha piu forza
		if (a.getSeme() == b.getSeme())
			return a.getForza() > b.getForza();
		//seme diverso e non briscola, non puo vincere
		return false;
	}
}
