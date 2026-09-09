package jbriscola.model;

import java.util.Comparator;
import java.util.List;

/**
 * ai con regole base:
 * - se apre il giro, gioca la carta che vale meno punti
 * - se risponde, prova a vincere spendendo poco se ci sono punti sul tavolo,
 *   altrimenti scarta la carta piu bassa
 */
public class GiocatoreAI extends Giocatore {

	public GiocatoreAI(String nome) {
		super(nome);
	}

	@Override
	public Carta scegliCarta(Tavolo tavolo, Seme briscola) {
		List<Carta> mano = getMano();

		// apro il giroe gioco la carta che vale meno
		if (tavolo.isVuoto())
			return cartaPiuBassa(mano);

		// punti gia sul tavolo
		int puntiSulTavolo = tavolo.getCarte().stream().mapToInt(Carta::getPunti).sum();

		// cerco la carta piu economica per vincere la presa adesso
		Carta vincente = mano.stream()
				.filter(c -> vinceConQuesta(c, tavolo, briscola))
				.min(Comparator.comparingInt(Carta::getPunti))
				.orElse(null);

		//se posso vincere e c'è da prendere allora prendo
		if (vincente != null && puntiSulTavolo > 0)
			return vincente;

		//altrimenti scarto la piu bassa
		return cartaPiuBassa(mano);
	}

	//la carta che vale meno punti in mano
	private Carta cartaPiuBassa(List<Carta> mano) {
		return mano.stream()
				.min(Comparator.comparingInt(Carta::getPunti).thenComparingInt(Carta::getForza))
				.orElse(mano.get(0));
	}

	//se giocassi carta ora vincerei? controllo contro le carte sul tavolo
	private boolean vinceConQuesta(Carta c, Tavolo tavolo, Seme briscola) {
		for (Carta altra : tavolo.getCarte()) {
			if (!battuta(c, altra, briscola))
				return false; //ce n'è una che mi batte
		}
		return true;
	}

	//uso la stessa logica di Tavolo.batte, qui confronto solo due carte
	private boolean battuta(Carta a, Carta b, Seme briscola) {
		boolean aBriscola = a.getSeme() == briscola;
		boolean bBriscola = b.getSeme() == briscola;

		if (aBriscola && !bBriscola)
			return true;
		if (!aBriscola && bBriscola)
			return false;
		if (a.getSeme() == b.getSeme())
			return a.getForza() > b.getForza();
		return false;
	}
}
