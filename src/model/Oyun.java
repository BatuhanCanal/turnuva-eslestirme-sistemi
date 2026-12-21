package model;

public enum Oyun {
    // Desteklenen oyunlar tanımlanıyor. Oyunlara özel kurallar belirleniyor.
    VALORANT("Valorant", (byte) 5, MacFormati.BO3),
    LOL("League of Legends", (byte) 5, MacFormati.BO3),
    OSU("osu!", (byte) 1, MacFormati.BO5),
    SATRANC("Satranç", (byte) 1, MacFormati.BO1);

    private final String gorunenAd;
    private final byte takimBoyutu;
    private final MacFormati varsayilanFormat;

    Oyun(String gorunenAd, byte takimBoyutu, MacFormati varsayilanFormat) {
        this.gorunenAd = gorunenAd;
        this.takimBoyutu = takimBoyutu;
        this.varsayilanFormat = varsayilanFormat;
    }

    // Setter metotları tanımlanıyor.
    public String getGorunenAd() {
        return gorunenAd;
    }

    public byte getTakimBoyutu() {
        return takimBoyutu;
    }

    public MacFormati getVarsayilanFormat() {
        return varsayilanFormat;
    }

    // Takımla mı oynanıyor yoksa bireysel mi kontrolü.
    public boolean takimOyunuMu() {
        return takimBoyutu > 1;
    }

    // Oyuncu kimliği Riot ID biçiminde mi olmalı?
    public boolean riotIdGerekirMi() {
        return this == VALORANT || this == LOL;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
