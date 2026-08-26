package jbriscola.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import jbriscola.controller.GameController;
import jbriscola.model.Carta;
import jbriscola.model.Evento;
import jbriscola.model.Partita;
import jbriscola.observer.Observable;
import jbriscola.observer.Observer;

/**
 * Il tavolo di gioco. E' un observer della partita: ogni volta che la partita
 * notifica un cambiamento, ridisegna mano, tavolo, briscola e punteggi.
 */
public class GiocoPanel extends JPanel implements Observer {

	private final GameController controller;
	private final Runnable tornaAlMenu; //cosa fare a fine partita

	private final JPanel pannelloMano;     //le mie carte cliccabili
	private final JPanel pannelloTavolo;    //le carte giocate nel giro
	private final JLabel etichettaBriscola;
	private final JLabel etichettaPunti;
	private final JLabel etichettaInfo;

	public GiocoPanel(GameController controller, Runnable tornaAlMenu) {
		this.controller = controller;
		this.tornaAlMenu = tornaAlMenu;
		setLayout(new BorderLayout(5, 5));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		setBackground(new Color(0, 110, 60)); //verde tavolo, piatto

		//in alto: briscola e punteggi
		JPanel alto = new JPanel(new FlowLayout(FlowLayout.LEFT));
		alto.setOpaque(false);
		etichettaBriscola = new JLabel();
		etichettaPunti = new JLabel();
		alto.add(etichettaBriscola);
		alto.add(new JLabel("   "));
		alto.add(etichettaPunti);
		add(alto, BorderLayout.NORTH);

		//centro: le carte sul tavolo
		pannelloTavolo = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		pannelloTavolo.setOpaque(false);
		add(pannelloTavolo, BorderLayout.CENTER);

		//basso: la mia mano + un'etichetta di stato
		JPanel basso = new JPanel(new BorderLayout());
		basso.setOpaque(false);
		etichettaInfo = new JLabel(" ");
		etichettaInfo.setForeground(Color.WHITE);
		pannelloMano = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
		pannelloMano.setOpaque(false);
		basso.add(etichettaInfo, BorderLayout.NORTH);
		basso.add(pannelloMano, BorderLayout.CENTER);
		add(basso, BorderLayout.SOUTH);
	}

	//avvia una nuova partita registrandosi come observer
	public void avvia() {
		controller.nuovaPartita(this);
		aggiornaTutto();
	}

	@Override
	public void update(Observable origine, Object arg) {
		//le notifiche possono arrivare dal timer, mi assicuro di stare sull'EDT
		SwingUtilities.invokeLater(() -> {
			aggiornaTutto();
			if (arg == Evento.PARTITA_FINITA)
				mostraEsito();
		});
	}

	private void aggiornaTutto() {
		Partita p = controller.getPartita();
		if (p == null)
			return;
		etichettaBriscola.setForeground(Color.WHITE);
		etichettaBriscola.setText("Briscola: " + p.getBriscola());
		etichettaPunti.setForeground(Color.WHITE);
		etichettaPunti.setText(p.getSquadraA().getNome() + " " + p.getSquadraA().getPunti()
				+ "  -  " + p.getSquadraB().getNome() + " " + p.getSquadraB().getPunti());

		boolean mioTurno = p.giocatoreDiTurno() == controller.getUmano();
		etichettaInfo.setText(mioTurno ? "Tocca a te: scegli una carta" : "Attendi...");

		disegnaTavolo(p);
		disegnaMano(p, mioTurno);
	}

	private void disegnaTavolo(Partita p) {
		pannelloTavolo.removeAll();
		//la mia squadra: io e il mio compagno
		var miaSquadra = p.getSquadraA().contiene(controller.getUmano())
				? p.getSquadraA() : p.getSquadraB();
		var giocate = p.getTavolo().getGiocate();
		for (int i = 0; i < giocate.size(); i++) {
			var giocata = giocate.get(i);
			var g = giocata.getGiocatore();
			boolean alleato = miaSquadra.contiene(g);

			//metto nome sopra la carta e coloro chi e della mia squadra
			JLabel nome = new JLabel(g == controller.getUmano() ? "Tu" : g.getNome(), JLabel.CENTER);
			nome.setForeground(alleato ? new Color(120, 230, 120) : new Color(255, 180, 180));

			CartaPanel cp = new CartaPanel(giocata.getCarta());
			//bordo verde per gli alleati, rosso per gli avversari
			cp.setBorder(BorderFactory.createLineBorder(
					alleato ? new Color(40, 200, 40) : new Color(200, 40, 40), 3));
			//l'ultima carta e quella appena giocata: la faccio comparire con l'effetto pop-in
			if (i == giocate.size() - 1)
				cp.popIn();

			JPanel cella = new JPanel(new BorderLayout(0, 2));
			cella.setOpaque(false);
			cella.add(nome, BorderLayout.NORTH);
			cella.add(cp, BorderLayout.CENTER);
			cella.add(etichettaCarta(giocata.getCarta()), BorderLayout.SOUTH);
			pannelloTavolo.add(cella);
		}
		pannelloTavolo.revalidate();
		pannelloTavolo.repaint();
	}

	private void disegnaMano(Partita p, boolean mioTurno) {
		pannelloMano.removeAll();
		for (Carta c : controller.getUmano().getMano()) {
			CartaPanel cp = new CartaPanel(c);
			//clic per giocare + ingrandimento al passaggio del mouse
			cp.addMouseListener(new java.awt.event.MouseAdapter() {
				@Override
				public void mouseClicked(java.awt.event.MouseEvent e) {
					if (controller.getPartita().giocatoreDiTurno() == controller.getUmano())
						controller.giocaUmano(c);
				}
				@Override
				public void mouseEntered(java.awt.event.MouseEvent e) {
					cp.setScala(1.15f); //un po' piu grande quando ci passo sopra
				}
				@Override
				public void mouseExited(java.awt.event.MouseEvent e) {
					cp.setScala(1f); //torna normale quando esco
				}
			});
			//carta + nome sotto
			JPanel cella = new JPanel(new BorderLayout(0, 2));
			cella.setOpaque(false);
			cella.add(cp, BorderLayout.CENTER);
			cella.add(etichettaCarta(c), BorderLayout.SOUTH);
			pannelloMano.add(cella);
		}
		pannelloMano.revalidate();
		pannelloMano.repaint();
	}

	//etichetta col nome della carta, es "3 di coppe"
	private JLabel etichettaCarta(Carta c) {
		JLabel l = new JLabel(c.getValore() + " di " + c.getSeme().toString().toLowerCase(), JLabel.CENTER);
		l.setForeground(Color.WHITE);
		l.setFont(new Font("SansSerif", Font.PLAIN, 11));
		return l;
	}

	private void mostraEsito() {
		Partita p = controller.getPartita();
		String msg;
		var vincitrice = p.vincitrice();
		if (vincitrice == null)
			msg = "Pareggio!";
		else if (vincitrice.contiene(controller.getUmano()))
			msg = "Hai vinto!";
		else
			msg = "Hai perso!";
		//mostro l'esito col punteggio finale, poi torno al menu
		msg += "\n" + p.getSquadraA().getNome() + " " + p.getSquadraA().getPunti()
				+ "  -  " + p.getSquadraB().getNome() + " " + p.getSquadraB().getPunti();
		javax.swing.JOptionPane.showMessageDialog(this, msg);
		tornaAlMenu.run();
	}
}
