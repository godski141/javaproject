package jbriscola.model;

import java.util.Comparator;
import java.util.List;

/**
 * Giocatore artificiale con strategia semplice a regole base:
 * - se apre il giro, gioca la carta che vale meno punti
 * - se risponde, prova a vincere la presa spendendo poco quando ci sono punti
 *   sul tavolo, altrimenti scarta la carta piu bassa
 */
public class GiocatoreAI extends Giocatore {

	public GiocatoreAI(String nome) {
		super(nome);
	}

	@Override
	public Carta scegliCarta(Tavolo tavolo, Seme briscola) {
		List<Carta> mano = getMano();

		//apro io il giro: gioco la carta meno preziosa
		if (tavolo.isVuoto())
			return cartaPiuBassa(mano);

		//quanti punti ci sono gia sul tavolo
		int puntiSulTavolo = tavolo.getCarte().stream().mapToInt(Carta::getPunti).sum();

		//cerco la carta piu economica con cui riuscirei a vincere la presa adesso
		Carta vincente = mano.stream()
				.filter(c -> vinceConQuesta(c, tavolo, briscola))
				.min(Comparator.comparingInt(Carta::getPunti))
				.orElse(null);

		//se posso vincere e c'e qualcosa da prendere, prendo
		if (vincente != null && puntiSulTavolo > 0)
			return vincente;

		//altrimenti non vale la pena: scarto la carta piu bassa
		return cartaPiuBassa(mano);
	}

	//la carta che vale meno punti in mano
	private Carta cartaPiuBassa(List<Carta> mano) {
		return mano.stream()
				.min(Comparator.comparingInt(Carta::getPunti).thenComparingInt(Carta::getForza))
				.orElse(mano.get(0));
	}

	//simula: se gioco c ora, vincerei la presa?
	private boolean vinceConQuesta(Carta c, Tavolo tavolo, Seme briscola) {
		Tavolo prova = new Tavolo();
		for (Tavolo.Giocata g : tavolo.getGiocate())
			prova.gioca(g.getGiocatore(), g.getCarta());
		prova.gioca(this, c);
		return prova.vincitore(briscola) == this;
	}
}
