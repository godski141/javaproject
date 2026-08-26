package jbriscola.view;

import java.awt.Image;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import jbriscola.model.Carta;
import jbriscola.model.Seme;

/**
 * Carica e ridimensiona le immagini delle carte da resources/cards.
 * Tiene una cache cosi non rileggo lo stesso file ogni volta.
 */
public class Immagini {

	public static final int LARGHEZZA = 80;
	public static final int ALTEZZA = 130;

	private static final String CARTELLA = "resources/cards/";
	private static final String CARTELLA_AVATAR = "resources/avatar/";
	private static final Map<String, ImageIcon> cache = new HashMap<>();

	//i nomi dei file avatar disponibili nella cartella, ordinati
	public static List<String> avatarDisponibili() {
		File dir = new File(CARTELLA_AVATAR);
		File[] file = dir.listFiles((d, nome) ->
				nome.toLowerCase().endsWith(".png") || nome.toLowerCase().endsWith(".jpg"));
		if (file == null)
			return List.of();
		return Stream.of(file)
				.map(File::getName)
				.sorted()
				.collect(Collectors.toList());
	}

	//carica un avatar ridimensionato alla dimensione richiesta (quadrato)
	public static ImageIcon avatar(String nomeFile, int lato) {
		if (nomeFile == null || nomeFile.isEmpty())
			return null;
		String chiave = "avatar:" + nomeFile + ":" + lato;
		if (cache.containsKey(chiave))
			return cache.get(chiave);
		ImageIcon icona = null;
		File f = new File(CARTELLA_AVATAR + nomeFile);
		if (f.exists()) {
			try {
				Image img = ImageIO.read(f);
				if (img != null)
					icona = new ImageIcon(img.getScaledInstance(lato, lato, Image.SCALE_SMOOTH));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		cache.put(chiave, icona);
		return icona;
	}

	//icona della carta gia ridimensionata
	public static ImageIcon carta(Carta c) {
		String nome = nomeFile(c.getSeme()) + "_" + c.getValore() + ".png";
		return carica(nome);
	}

	//il retro, per le carte coperte degli avversari
	public static ImageIcon retro() {
		return carica("retro.png");
	}

	private static String nomeFile(Seme s) {
		switch (s) {
			case BASTONI: return "bastoni";
			case COPPE: return "coppe";
			case DENARI: return "denari";
			case SPADE: return "spade";
			default: return "";
		}
	}

	//carica dal file, scala e mette in cache; null se il file non c'e
	private static ImageIcon carica(String nome) {
		if (cache.containsKey(nome))
			return cache.get(nome);
		ImageIcon icona = null;
		File f = new File(CARTELLA + nome);
		if (f.exists()) {
			try {
				Image img = ImageIO.read(f);
				if (img != null) {
					Image scalata = img.getScaledInstance(LARGHEZZA, ALTEZZA, Image.SCALE_SMOOTH);
					icona = new ImageIcon(scalata);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		cache.put(nome, icona);
		return icona;
	}
}
