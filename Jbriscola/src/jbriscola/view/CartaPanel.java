package jbriscola.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.Timer;
import jbriscola.model.Carta;

/**
 * Disegna una singola carta. Se l'immagine c'e la mostra, altrimenti disegna
 * un rettangolo bianco con scritto il valore e il seme (cosi funziona anche
 * senza immagini). Gestisce anche gli effetti di fade e di ingrandimento.
 */
public class CartaPanel extends JComponent {

	private Carta carta;
	private boolean coperta; //se true mostro il retro
	private float alpha = 1f; //trasparenza, per l'effetto fade (0 = invisibile, 1 = pieno)
	private float scala = 1f; //fattore di ingrandimento (1 = dimensione normale)

	public CartaPanel(Carta carta) {
		this.carta = carta;
		this.coperta = false;
		setPreferredSize(new Dimension(Immagini.LARGHEZZA, Immagini.ALTEZZA));
	}

	//effetto "pop-in": la carta appare in dissolvenza e cresce dal piccolo al normale
	public void popIn() {
		alpha = 0f;
		scala = 0.5f;
		Timer t = new Timer(25, null);
		t.addActionListener(e -> {
			alpha += 0.1f;     //la trasparenza sale verso 1
			scala += 0.06f;    //la dimensione cresce verso 1
			if (alpha >= 1f && scala >= 1f) {
				alpha = 1f;
				scala = 1f;
				t.stop();
			}
			repaint();
		});
		t.start();
	}

	//imposta subito un ingrandimento fisso (usato per l'hover col mouse)
	public void setScala(float s) {
		this.scala = s;
		repaint();
	}

	public Carta getCarta() {
		return carta;
	}

	public void setCoperta(boolean coperta) {
		this.coperta = coperta;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;

		//trasparenza corrente per il fade
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

		//ingrandimento: parto dal centro del componente cosi cresce/rimpicciolisce verso il centro
		int w = getWidth();
		int h = getHeight();
		g2.translate(w / 2.0, h / 2.0); //sposto l'origine al centro
		g2.scale(scala, scala);          //applico il fattore di scala
		g2.translate(-w / 2.0, -h / 2.0); //riporto l'origine in alto a sinistra

		ImageIcon icona = coperta ? Immagini.retro() : Immagini.carta(carta);
		if (icona != null) {
			g2.drawImage(icona.getImage(), 0, 0, this);
			return;
		}
		//fallback se manca l'immagine: rettangolo col testo
		g2.setColor(Color.WHITE);
		g2.fillRect(0, 0, w - 1, h - 1);
		g2.setColor(Color.BLACK);
		g2.drawRect(0, 0, w - 1, h - 1);
		if (coperta) {
			g2.setColor(new Color(150, 0, 0));
			g2.fillRect(4, 4, w - 9, h - 9);
			return;
		}
		g2.setFont(new Font("SansSerif", Font.BOLD, 14));
		g2.drawString("" + carta.getValore(), 6, 18);
		g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
		g2.drawString(carta.getSeme().toString().toLowerCase(), 6, h - 8);
	}
}
