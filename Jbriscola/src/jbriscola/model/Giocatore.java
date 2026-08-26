package jbriscola.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Un giocatore della partita. Tiene la mano di carte e le carte vinte.
 * Questa e la base comune fra il giocatore umano e quelli artificiali.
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

	//toglie la carta dalla mano quando viene giocata
	public void giocaCarta(Carta c) {
		mano.remove(c);
	}

	//le carte prese vincendo una presa, servono per contare i punti a fine partita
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
	 * Decide quale carta giocare. L'umano la sceglie dalla view, l'AI decide
	 * da sola.
	 * @param tavolo le carte gia giocate nel giro
	 * @param briscola il seme di briscola
	 * @return la carta da giocare
	 */
	public abstract Carta scegliCarta(Tavolo tavolo, Seme briscola);
}
