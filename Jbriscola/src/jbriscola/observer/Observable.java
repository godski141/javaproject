package jbriscola.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * chi puo essere osservato, tiene gli observer e li avvisa
 * il model estende questa classe cosi la view si aggiorna senza che il model la conosca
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

	//avvisa tutti gli observer che lo stato è cambiato
	protected void notifyObservers(Object arg) {
		//copia per evitare problemi se un observer si rimuove durante l'update
		for (Observer o : new ArrayList<>(observers))
			o.update(this, arg);
	}
}
