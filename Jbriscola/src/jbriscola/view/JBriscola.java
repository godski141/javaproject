package jbriscola.view;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import jbriscola.controller.GameController;
import jbriscola.model.GestoreProfili;
import jbriscola.model.Profilo;

/**
 * Finestra principale del gioco e punto di avvio (contiene il main).
 * Usa un CardLayout per passare dalla schermata del profilo a quella di gioco.
 */
public class JBriscola extends JFrame {

	private final CardLayout layout;
	private final GestoreProfili gestore;

	public JBriscola() {
		setTitle("JBriscola");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(700, 500);
		setLocationRelativeTo(null);

		layout = new CardLayout();
		setLayout(layout);

		gestore = new GestoreProfili();

		mostraMenu();
	}

	//mostra la schermata profilo; la ricreo ogni volta cosi le statistiche sono aggiornate
	private void mostraMenu() {
		ProfiloPanel profilo = new ProfiloPanel(gestore, this::iniziaGioco);
		add(profilo, "profilo");
		layout.show(getContentPane(), "profilo");
	}

	private void iniziaGioco(Profilo p) {
		GameController controller = new GameController(p, gestore);
		//a fine partita torno al menu
		GiocoPanel gioco = new GiocoPanel(controller, this::mostraMenu);
		add(gioco, "gioco");
		layout.show(getContentPane(), "gioco");
		gioco.avvia();
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new JBriscola().setVisible(true));
	}
}
