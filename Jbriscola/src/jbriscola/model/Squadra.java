package jbriscola.model;

import java.util.List;

/**
 * Una squadra di due giocatori. In una partita 2 vs 2 i punti delle carte
 * vinte dai due compagni si sommano.
 */
public class Squadra {

	private final String nome;
	private final Giocatore primo;
	private final Giocatore secondo;

	public Squadra(String nome, Giocatore primo, Giocatore secondo) {
		this.nome = nome;
		this.primo = primo;
		this.secondo = secondo;
	}

	public String getNome() {
		return nome;
	}

	public Giocatore getPrimo() {
		return primo;
	}

	public Giocatore getSecondo() {
		return secondo;
	}

	public boolean contiene(Giocatore g) {
		return g == primo || g == secondo;
	}

	//somma i punti di tutte le carte vinte dai due compagni
	public int getPunti() {
		return List.of(primo, secondo).stream()
				.flatMap(g -> g.getCarteVinte().stream())
				.mapToInt(Carta::getPunti)
				.sum();
	}
}
