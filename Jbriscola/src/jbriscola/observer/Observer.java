package jbriscola.observer;

/**
 * Chi vuole essere avvisato quando un Observable cambia stato.
 * Nel gioco la view implementa questa interfaccia per aggiornarsi.
 */
public interface Observer {

	//chiamato dall'observable quando succede qualcosa; arg dice cosa
	void update(Observable origine, Object arg);
}
