package jbriscola.model;

/**
 * Il giocatore umano. La carta non la decide il model: la sceglie l'utente
 * dalla view, quindi qui scegliCarta non viene usato per decidere da solo.
 */
public class GiocatoreUmano extends Giocatore {

	public GiocatoreUmano(String nome) {
		super(nome);
	}

	@Override
	public Carta scegliCarta(Tavolo tavolo, Seme briscola) {
		//la scelta arriva dall'interazione dell'utente, non da qui
		return null;
	}
}
