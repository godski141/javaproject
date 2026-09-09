package jbriscola.observer;

/**
 * chi vuole essere avvisato quando un Observable cambia stato
 * la view implementa questa interfaccia per aggiornarsi
 */
public interface Observer {

	//chiamato quando succede qualcosa, arg dice cosa
	void update(Observable origine, Object arg);
}
