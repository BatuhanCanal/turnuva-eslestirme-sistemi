package model;

import exception.GecersizDegerException;
import java.util.Locale;

public class Oyuncu extends Katilimci {

    public static final int TAG_EN_AZ = 2;
    public static final int TAG_EN_FAZLA = 5;
    public static final char RIOT_AYIRICI = '#';

    private String oyunIciId;

    // Varsayılan elo ile yeni oyuncu.
    public Oyuncu(int turnuvaNo, String ad, String oyunIciId) {
        this(turnuvaNo, ad, oyunIciId, VARSAYILAN_ELO);
    }

    // Verilen elo ile yeni oyuncu.
    public Oyuncu(int turnuvaNo, String ad, String oyunIciId, double elo) {
        super(turnuvaNo, ad, elo);
        setOyunIciId(oyunIciId);
    }

    // Dosyadan yükleme. Kayıt numarası dosyadan gelir.
    public Oyuncu(
        int kayitNo,
        int turnuvaNo,
        String ad,
        String oyunIciId,
        double elo
    ) {
        super(kayitNo, turnuvaNo, ad, elo);
        setOyunIciId(oyunIciId);
    }

    // Dosyadaki OYUNCU satırından oyuncu oluşturur. Alan sayısı eksikse veya ilk değer OYUNCU değilse GecersizDegerException verir.
    public static Oyuncu satirdanOlustur(String[] alanlar) {
        if (
            alanlar.length < ORTAK_ALAN_SAYISI || !"OYUNCU".equals(alanlar[0])
        ) {
            throw new GecersizDegerException("Hatalı OYUNCU satırı.");
        }
        Oyuncu oyuncu = new Oyuncu(
            Integer.parseInt(alanlar[1].trim()),
            Integer.parseInt(alanlar[2].trim()),
            alanlar[3],
            alanlar[4],
            Double.parseDouble(alanlar[5].trim())
        );
        oyuncu.istatistikleriYukle(alanlar);
        return oyuncu;
    }

    // Oyun içi ID'yi doğrular ve boşlukları kırpılmış halini döndürür.
    public static String oyunIciIdDogrula(String oyunIciId) {
        if (oyunIciId == null || oyunIciId.trim().isEmpty()) {
            throw new GecersizDegerException("Oyun içi kimlik boş olamaz.");
        }
        String temiz = oyunIciId.trim();
        if (temiz.contains(";") || temiz.contains(",")) {
            throw new GecersizDegerException(
                "Oyun içi kimlik ; ve , içeremez: " + temiz
            );
        }
        if (temiz.indexOf(RIOT_AYIRICI) >= 0) {
            if (
                temiz.indexOf(RIOT_AYIRICI) != temiz.lastIndexOf(RIOT_AYIRICI)
            ) {
                throw new GecersizDegerException(
                    "Riot ID'de yalnızca bir adet # olabilir: " + temiz
                );
            }
            String oyunIciAd = temiz.substring(0, temiz.indexOf(RIOT_AYIRICI));
            String tag = temiz.substring(temiz.indexOf(RIOT_AYIRICI) + 1);
            if (oyunIciAd.isEmpty()) {
                throw new GecersizDegerException(
                    "Riot ID'de # işaretinden önce bir ad olmalı: " + temiz
                );
            }
            if (tag.length() < TAG_EN_AZ || tag.length() > TAG_EN_FAZLA) {
                throw new GecersizDegerException(
                    "TAG " +
                        TAG_EN_AZ +
                        "-" +
                        TAG_EN_FAZLA +
                        " karakter olmalı: " +
                        temiz
                );
            }
        }
        return temiz;
    }

    // Kimlik numarası Riot ID biçiminde mi?
    public boolean riotIdMi() {
        return oyunIciId.indexOf(RIOT_AYIRICI) >= 0;
    }

    // Riot ID'si varsa # öncesindeki kısmı değilsede direkt adı döndüren getter.
    public String getOyunIciAd() {
        return riotIdMi()
            ? oyunIciId.substring(0, oyunIciId.indexOf(RIOT_AYIRICI))
            : oyunIciId;
    }

    // Riot ID'nin Tag kısmını büyük harfle, Riot ID değilse boş metin döndürür.
    public String getTag() {
        return riotIdMi()
            ? oyunIciId
                  .substring(oyunIciId.indexOf(RIOT_AYIRICI) + 1)
                  .toUpperCase(Locale.ROOT)
            : "";
    }

    // Bu oyunun kadrosunda yer alabilir mi? Valorant ve Lol, Riot ID ister.
    public boolean kadroyaUygunMu(Oyun oyun) {
        return !oyun.riotIdGerekirMi() || riotIdMi();
    }

    // Tekrar kaydı önleyen anahtar oyun içi kimlik.
    @Override
    public String benzersizAnahtar() {
        return oyunIciId;
    }

    // Oyuncu yalnızca bireysel oyunların turnuvasına doğrudan katılabilir.
    @Override
    public boolean oyunaUygunMu(Oyun oyun) {
        return !oyun.takimOyunuMu() && kadroyaUygunMu(oyun);
    }

    // Ekranda görünen tür.
    @Override
    public String katilimciTuru() {
        return "Oyuncu";
    }

    // OYUNCU;ortak alanlar formatına dönüştürür.
    @Override
    public String dosyaSatirinaDonustur() {
        return kayitTuru() + ";" + ortakAlanlarSatiri();
    }

    // Satır türü.
    @Override
    public String kayitTuru() {
        return "OYUNCU";
    }

    // Örnek olarak "#1 Batuhan [Oyuncu] ELO 1200 | 2G 1M | 6 puan | Batu#TR1"
    @Override
    public String toString() {
        return super.toString() + " | " + oyunIciId;
    }

    // Getter Setter metotları tanımlanıyor.
    // Oyun içi kimliği döndürür.
    public String getOyunIciId() {
        return oyunIciId;
    }

    // Kimliği doğrulayıp atar.
    public final void setOyunIciId(String oyunIciId) {
        this.oyunIciId = oyunIciIdDogrula(oyunIciId);
    }
}
