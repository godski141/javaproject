package jbriscola.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import jbriscola.model.GestoreProfili;
import jbriscola.model.Profilo;

/**
 * Schermata iniziale: scegli un profilo gia salvato oppure creane uno nuovo,
 * vedi le statistiche e l'avatar, e avvii la partita.
 */
public class ProfiloPanel extends JPanel {

	private static final int DIM_AVATAR = 64; //lato dell'anteprima avatar

	private final GestoreProfili gestore;
	private final JComboBox<String> elenco;
	private final JLabel statistiche;
	private final JLabel anteprimaAvatar; //mostra l'avatar del profilo scelto
	private final JTextField nuovoNick;
	private final JPanel scelteAvatar;     //i bottoni-immagine per scegliere l'avatar
	private String avatarScelto;            //nome file dell'avatar selezionato per il nuovo profilo

	//la finestra principale mi dice cosa fare quando si preme gioca
	public interface Avvio {
		void avviaPartita(Profilo profilo);
	}

	public ProfiloPanel(GestoreProfili gestore, Avvio avvio) {
		this.gestore = gestore;
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JLabel titolo = new JLabel("JBriscola", JLabel.CENTER);
		add(titolo, BorderLayout.NORTH);

		//pannello centrale in colonna: BoxLayout rispetta le dimensioni delle immagini
		//(con GridLayout le righe avevano tutte la stessa altezza e croppavano l'avatar)
		JPanel centro = new JPanel();
		centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

		elenco = new JComboBox<>();
		elenco.setMaximumSize(new Dimension(200, 30));
		aggiornaElenco();
		centro.add(intestazione("Profilo:"));
		centro.add(elenco);
		centro.add(spazio());

		anteprimaAvatar = new JLabel("", JLabel.CENTER);
		anteprimaAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);
		centro.add(anteprimaAvatar);

		statistiche = new JLabel(" ", JLabel.CENTER);
		statistiche.setAlignmentX(Component.CENTER_ALIGNMENT);
		centro.add(statistiche);
		centro.add(spazio());
		elenco.addActionListener(e -> aggiornaProfiloMostrato());

		//creazione nuovo profilo: nickname + scelta avatar a immagini
		JPanel creazione = new JPanel(new FlowLayout(FlowLayout.LEFT));
		creazione.setAlignmentX(Component.CENTER_ALIGNMENT);
		nuovoNick = new JTextField(8);
		JButton creaBtn = new JButton("Crea");
		creazione.add(new JLabel("Nuovo nick:"));
		creazione.add(nuovoNick);
		creazione.add(creaBtn);
		centro.add(creazione);

		centro.add(intestazione("Scegli avatar:"));
		scelteAvatar = new JPanel(new FlowLayout(FlowLayout.CENTER));
		scelteAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);
		costruisciScelteAvatar();
		centro.add(scelteAvatar);

		creaBtn.addActionListener(e -> creaProfilo());

		add(centro, BorderLayout.CENTER);

		//bottone gioca
		JButton gioca = new JButton("Gioca");
		add(gioca, BorderLayout.SOUTH);
		gioca.addActionListener(e -> {
			Profilo p = profiloSelezionato();
			if (p == null) {
				JOptionPane.showMessageDialog(this, "Seleziona o crea un profilo");
				return;
			}
			avvio.avviaPartita(p);
		});

		aggiornaProfiloMostrato();
	}

	//etichetta allineata a sinistra per il BoxLayout
	private JLabel intestazione(String testo) {
		JLabel l = new JLabel(testo);
		l.setAlignmentX(Component.CENTER_ALIGNMENT);
		return l;
	}

	//un po' di spazio verticale fra i blocchi
	private Component spazio() {
		return javax.swing.Box.createVerticalStrut(10);
	}

	//crea un bottone-immagine per ogni avatar disponibile nella cartella
	private void costruisciScelteAvatar() {
		for (String nomeFile : Immagini.avatarDisponibili()) {
			JButton b = new JButton(Immagini.avatar(nomeFile, 48));
			b.setToolTipText(nomeFile);
			b.addActionListener(e -> {
				avatarScelto = nomeFile;
				//evidenzio quello scelto con un bordo
				for (var comp : scelteAvatar.getComponents())
					((JButton) comp).setBorder(null);
				b.setBorder(BorderFactory.createLineBorder(new Color(40, 120, 220), 3));
			});
			scelteAvatar.add(b);
		}
	}

	private void aggiornaElenco() {
		DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
		gestore.getProfili().forEach(p -> model.addElement(p.getNickname()));
		elenco.setModel(model);
	}

	private Profilo profiloSelezionato() {
		Object sel = elenco.getSelectedItem();
		if (sel == null)
			return null;
		return gestore.trova(sel.toString());
	}

	//aggiorna avatar e statistiche del profilo attualmente scelto nella combo
	private void aggiornaProfiloMostrato() {
		Profilo p = profiloSelezionato();
		if (p == null) {
			anteprimaAvatar.setIcon(null);
			statistiche.setText("nessun profilo");
			return;
		}
		anteprimaAvatar.setIcon(Immagini.avatar(p.getAvatar(), DIM_AVATAR));
		statistiche.setText("giocate: " + p.getGiocate()
				+ "  vinte: " + p.getVinte()
				+ "  perse: " + p.getPerse());
	}

	private void creaProfilo() {
		String nick = nuovoNick.getText().trim();
		if (nick.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Inserisci un nickname");
			return;
		}
		if (avatarScelto == null) {
			JOptionPane.showMessageDialog(this, "Scegli un avatar");
			return;
		}
		Profilo p = gestore.crea(nick, avatarScelto);
		if (p == null) {
			JOptionPane.showMessageDialog(this, "Nickname gia esistente");
			return;
		}
		nuovoNick.setText("");
		aggiornaElenco();
		elenco.setSelectedItem(nick);
		aggiornaProfiloMostrato();
	}
}
