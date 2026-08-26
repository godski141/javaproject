package jbriscola.model;

/**
 * Una carta del mazzo: ha un seme e un valore da 1 a 10.
 * Una volta creata non cambia piu.
 */
public class Carta {

	private final Seme seme;
	private final int valore;

	/**
	 * Crea una carta.
	 * @param seme il seme della carta
	 * @param valore il valore, da 1 a 10
	 */
	public Carta(Seme seme, int valore) {
		if (valore < 1 || valore > 10)
			throw new IllegalArgumentException("valore carta non valido: " + valore);
		this.seme = seme;
		this.valore = valore;
	}

	public Seme getSeme() {
		return seme;
	}

	public int getValore() {
		return valore;
	}

	/**
	 * Punti che vale la carta nella briscola.
	 * @return asso 11, tre 10, re 4, cavallo 3, fante 2, le altre 0
	 */
	public int getPunti() {
		switch (valore) {
			case 1: return 11; //asso
			case 3: return 10; //tre
			case 10: return 4; //re
			case 9: return 3;  //cavallo
			case 8: return 2;  //fante
			default: return 0;
		}
	}

	/**
	 * Forza della carta, serve a stabilire chi vince la presa.
	 * L'ordine e asso, tre, re, cavallo, fante, poi 7 6 5 4 2.
	 * @return un numero piu alto per le carte piu forti
	 */
	public int getForza() {
		switch (valore) {
			case 1: return 10; //asso
			case 3: return 9;  //tre
			case 10: return 8; //re
			case 9: return 7;  //cavallo
			case 8: return 6;  //fante
			default: return valore - 1; //2->1, 4->3, 5->4, 6->5, 7->6
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Carta)) return false;
		Carta altra = (Carta) o;
		return valore == altra.valore && seme == altra.seme;
	}

	@Override
	public int hashCode() {
		return seme.hashCode() * 31 + valore;
	}

	@Override
	public String toString() {
		return valore + " di " + seme;
	}
}
