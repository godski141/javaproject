package jbriscola.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Chi puo essere osservato: tiene una lista di observer e li avvisa.
 * Il model estende questa classe cosi la view si registra e viene aggiornata
 * senza che il model conosca la view.
 */
public abstract class Observable {

	private final List<Observer> observers = new ArrayList<>();

	public void addObserver(Observer o) {
		if (o != null && !observers.contains(o))
			observers.add(o);
	}

	public void removeObserver(Observer o) {
		observers.remove(o);
	}

	//avvisa tutti gli observer registrati che lo stato e cambiato
	protected void notifyObservers(Object arg) {
		//copia per evitare problemi se un observer si rimuove durante l'update
		for (Observer o : new ArrayList<>(observers))
			o.update(this, arg);
	}
}
