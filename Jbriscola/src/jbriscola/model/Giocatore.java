package jbriscola.model;

import java.util.ArrayList;
import java.util.List;

/**
 * giocatore della partita, tiene la mano e le carte vinte
 * base comune fra giocatore umano e artificiale
 */
public abstract class Giocatore {

	private final String nome;
	private final List<Carta> mano;
	private final List<Carta> carteVinte;

	public Giocatore(String nome) {
		this.nome = nome;

		this.mano = new ArrayList<>();
		this.carteVinte = new ArrayList<>();
	}

	public String getNome() {
		return nome;
	}

	public List<Carta> getMano() {
		return mano;
	}

	public void aggiungiInMano(Carta c) {
		if (c != null)
			mano.add(c);
	}

	//tolgo la carta dalla mano quando la gioco
	public void giocaCarta(Carta c) {
		mano.remove(c);
	}

	//carte vinte con le prese, servono per i punti a fine partita
	public void aggiungiCarteVinte(List<Carta> prese) {
		carteVinte.addAll(prese);
	}

	public List<Carta> getCarteVinte() {
		return carteVinte;
	}

	public boolean haCarte() {
		return !mano.isEmpty();
	}

	/**
	 * Sceglie la carta da giocare, l'umano la sceglie dalla view, l'ai da sola
	 * @param tavolo carte gia giocate nel giro
	 * @param briscola seme di briscola
	 * @return carta da giocare
	 */
	public abstract Carta scegliCarta(Tavolo tavolo, Seme briscola);
}
