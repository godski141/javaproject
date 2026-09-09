package jbriscola.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * mazzo da 40 carte, si pesca dalla cima
 */
public class Mazzo {

	private final List<Carta> carte;

	public Mazzo() {
		//genero le 40 carte, ogni seme con valori da 1 a 10
		carte = new ArrayList<>();

		for (Seme s : Seme.values())
			for (int v = 1; v <= 10; v++)
				carte.add(new Carta(s, v));
	}

	public void mescola() {
		Collections.shuffle(carte);
	}

	/**
	 * pesca la carta in cima al mazzo
	 * @return carta pescata, o null se il mazzo è finito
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
