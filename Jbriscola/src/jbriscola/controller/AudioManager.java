package jbriscola.controller;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Riproduce i sample audio del gioco. E' un singleton: una sola istanza per
 * tutto il programma. Se un file audio non c'e, non fa niente (cosi il gioco
 * funziona anche senza i suoni).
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

	//riproduce il file audio col nome dato (es. "carta.wav")
	public void play(String nomeFile) {
		File f = new File(CARTELLA + nomeFile);
		if (!f.exists())
			return; //nessun suono se manca il file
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
