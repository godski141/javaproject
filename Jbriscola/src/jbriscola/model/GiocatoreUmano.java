package jbriscola.model;

/**
 * giocatore umano, la carta la sceglie dalla view non da solo
 */
public class GiocatoreUmano extends Giocatore {

	public GiocatoreUmano(String nome) {
		super(nome);
	}

	@Override
	public Carta scegliCarta(Tavolo tavolo, Seme briscola) {
		//la scelta arriva dalla view, non da qui
		return null;
	}
}
