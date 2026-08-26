package jbriscola.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/**
 * Il mazzo da 40 carte. Si pesca dalla cima.
 */
public class Mazzo {

	private final List<Carta> carte;

	public Mazzo() {
		//genero tutte le 40 carte: per ogni seme i valori da 1 a 10
		carte = Stream.of(Seme.values())
				.flatMap(s -> Stream.iterate(1, v -> v + 1).limit(10).map(v -> new Carta(s, v)))
				.collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
	}

	public void mescola() {
		Collections.shuffle(carte);
	}

	/**
	 * Pesca la carta in cima al mazzo.
	 * @return la carta pescata, oppure null se il mazzo e finito
	 */
	public Carta pesca() {
		if (carte.isEmpty())
			return null;
		return carte.remove(carte.size() - 1);
	}

	public boolean isVuoto() {
		return carte.isEmpty();
	}

	public int carteRimaste() {
		return carte.size();
	}
}
