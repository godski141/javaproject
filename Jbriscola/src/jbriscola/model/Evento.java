package jbriscola.model;

/**
 * I tipi di evento che la partita notifica alla view tramite l'observer.
 */
public enum Evento {
	PARTITA_INIZIATA,
	CARTA_GIOCATA,
	PRESA_CHIUSA,
	CARTE_PESCATE,
	PARTITA_FINITA
}
