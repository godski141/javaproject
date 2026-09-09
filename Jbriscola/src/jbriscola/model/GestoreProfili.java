package jbriscola.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * carica e salva i profili su un file properties
 * cosi le statistiche restano memorizzate anche dopo aver chiuso il gioco
 */
public class GestoreProfili {

	private static final String FILE = "profili.properties";

	private final List<Profilo> profili;

	public GestoreProfili() {
		profili = new ArrayList<>();
		carica();
	}

	public List<Profilo> getProfili() {
		return profili;
	}

	/**
	 * cerca il profilo con questo nickname
	 * @param nickname nickname da cercare
	 * @return profilo trovato, o null se non c'è
	 */
	public Profilo trova(String nickname) {
		return profili.stream()
				.filter(p -> p.getNickname().equals(nickname))
				.findFirst()
				.orElse(null);
	}

	/**
	 * crea un profilo nuovo se il nickname è libero, e salva subito
	 * @param nickname nickname del nuovo profilo
	 * @param avatar file avatar scelto
	 * @return profilo creato, o null se il nickname esiste gia
	 */
	public Profilo crea(String nickname, String avatar) {
		if (trova(nickname) != null)
			return null;

		Profilo p = new Profilo(nickname, avatar);
		profili.add(p);
		salva();
		return p;
	}

	//legge i profili dal file, se c'è
	private void carica() {
		File f = new File(FILE);
		if (!f.exists())
			return;

		Properties prop = new Properties();
		try (FileInputStream in = new FileInputStream(f)) {
			prop.load(in);
		} catch (IOException e) {
			e.printStackTrace();
			return;
		}

		//nicknames tiene la lista separata da virgole
		String elenco = prop.getProperty("nicknames", "");
		if (elenco.isEmpty())
			return;

		for (String nick : elenco.split(",")) {
			String avatar = prop.getProperty(nick + ".avatar", "");
			Profilo p = new Profilo(nick, avatar);
			p.setStatistiche(
					leggiInt(prop, nick + ".giocate"),
					leggiInt(prop, nick + ".vinte"),
					leggiInt(prop, nick + ".perse"));
			profili.add(p);
		}
	}

	private int leggiInt(Properties prop, String chiave) {
		try {
			return Integer.parseInt(prop.getProperty(chiave, "0"));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	//scrive tutto sul file
	public void salva() {
		Properties prop = new Properties();
		String elenco = String.join(",",
				profili.stream().map(Profilo::getNickname).toList());
		prop.setProperty("nicknames", elenco);
		for (Profilo p : profili) {
			String n = p.getNickname();
			prop.setProperty(n + ".avatar", p.getAvatar());
			prop.setProperty(n + ".giocate", String.valueOf(p.getGiocate()));
			prop.setProperty(n + ".vinte", String.valueOf(p.getVinte()));
			prop.setProperty(n + ".perse", String.valueOf(p.getPerse()));
		}

		try (FileOutputStream out = new FileOutputStream(FILE)) {
			prop.store(out, "profili jbriscola");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
