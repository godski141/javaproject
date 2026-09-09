package jbriscola.controller;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * riproduce i suoni del gioco, è un singleton (una sola istanza)
 * se manca il file audio non fa niente, il gioco va avanti lo stesso
 */
public class AudioManager {

	private static AudioManager instance;
	private static final String CARTELLA = "resources/audio/";

	private AudioManager() {
	}

	public static AudioManager getInstance() {
		if (instance == null)
			instance = new AudioManager();

		return instance;
	}

	//suona il file dato, tipo "carta.wav"
	public void play(String nomeFile) {
		File f = new File(CARTELLA + nomeFile);
		if (!f.exists())
			return; //file non trovato, niente suono

		try {
			InputStream in = new BufferedInputStream(new FileInputStream(f));
			AudioInputStream audioIn = AudioSystem.getAudioInputStream(in);
			Clip clip = AudioSystem.getClip();
			clip.open(audioIn);
			clip.start();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
