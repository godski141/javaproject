package jbriscola.model;

/**
 * Il profilo di un utente: nickname, immagine avatar e statistiche delle
 * partite (giocate, vinte, perse).
 */
public class Profilo {

	private String nickname;
	private String avatar; //nome del file avatar dentro resources/avatar
	private int giocate;
	private int vinte;
	private int perse;

	public Profilo(String nickname, String avatar) {
		this.nickname = nickname;
		this.avatar = avatar;
		this.giocate = 0;
		this.vinte = 0;
		this.perse = 0;
	}

	public String getNickname() {
		return nickname;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public int getGiocate() {
		return giocate;
	}

	public int getVinte() {
		return vinte;
	}

	public int getPerse() {
		return perse;
	}

	//aggiorna le statistiche a fine partita
	public void registraVittoria() {
		giocate++;
		vinte++;
	}

	public void registraSconfitta() {
		giocate++;
		perse++;
	}

	//per impostare i valori quando ricarico il profilo da file
	public void setStatistiche(int giocate, int vinte, int perse) {
		this.giocate = giocate;
		this.vinte = vinte;
		this.perse = perse;
	}
}
