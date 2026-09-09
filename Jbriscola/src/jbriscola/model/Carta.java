package jbriscola.model;

/**
 * carta del mazzo, seme + valore da 1 a 10
 * una volta creata non cambia piu
 */
public class Carta {

	private final Seme seme;
	private final int valore;

	/**
	 * crea la carta
	 * @param seme seme della carta
	 * @param valore valore da 1 a 10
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
	 * punti della carta per il conteggio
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
	 * quanto pesa la carta per vincere la presa
	 * ordine asso tre re cavallo fante poi 7 6 5 4 2
	 * @return piu alto = carta piu forte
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
		return valore; //le carte stanno in liste, non serve un hash preciso
	}

	@Override
	public String toString() {
		return valore + " di " + seme;
	}
}
