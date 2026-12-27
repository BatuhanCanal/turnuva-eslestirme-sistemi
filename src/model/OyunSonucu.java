package model;

import exception.GecersizDegerException;
import exception.GecersizSkorException;

// bo1 bo3 bo5 gibi serilerin icindeki tek bi oyunun skorunu tutuyo
// osu gibi oyunlarda skor milyonlara ciktigi icin int yerine long kullandik
public class OyunSonucu {

    private int oyunNo;      // serideki kacinci oyun oldugu (1, 2, 3...)
    private long skor1;      // 1. tarafin skoru
    private long skor2;      // 2. tarafin skoru
    private String aciklama; // harita ya da beatmap adi gibi istege bagli not

    // aciklama girilmeden oyun sonucu olusturmak icin
    public OyunSonucu(int oyunNo, long skor1, long skor2) {
        this(oyunNo, skor1, skor2, "");
    }

    // tum alanlari setter ustunden dogrulayarak nesneyi kuruyo
    public OyunSonucu(int oyunNo, long skor1, long skor2, String aciklama) {
        setOyunNo(oyunNo);
        setSkorlar(skor1, skor2);
        setAciklama(aciklama);
    }

    // serideki oyun numarasini veriyo
    public int getOyunNo() {
        return oyunNo;
    }

    // oyun numarasi 0 ya da eksi gelirse direkt hata firlatiyor
    public void setOyunNo(int oyunNo) {
        if (oyunNo <= 0) {
            throw new GecersizDegerException("Oyun numarası 1'den küçük olamaz.");
        }
        this.oyunNo = oyunNo;
    }

    // 1. tarafin skorunu veriyor
    public long getSkor1() {
        return skor1;
    }

    // 2. tarafin skorunu veriyor
    public long getSkor2() {
        return skor2;
    }

    // iki skoru beraber kontrol ediyor negatif ya da berabere olmasina izin vermiyor
    // 0 skor serbest cunku valorantta 13-0 ya da satrancta 1-0 olabiliyor
    public void setSkorlar(long skor1, long skor2) {
        if (skor1 < 0 || skor2 < 0) {
            throw new GecersizSkorException("Skor negatif olamaz.");
        }
        if (skor1 == skor2) {
            throw new GecersizSkorException("Skor berabere olamaz.");
        }
        this.skor1 = skor1;
        this.skor2 = skor2;
    }

    // oyunun aciklamasini veriyor
    public String getAciklama() {
        return aciklama;
    }

    // dosya formatini bozacak karakterler girilirse engelliyo nolur nolmaz
    public void setAciklama(String aciklama) {
        if (aciklama == null) {
            this.aciklama = "";
            return;
        }
        if (aciklama.contains(";") || aciklama.contains(",") || aciklama.contains("@")) {
            throw new GecersizDegerException("Açıklama ';', ',' veya '@' karakteri içeremez.");
        }
        this.aciklama = aciklama.trim();
    }

    // bu oyunu 1. taraf mi aldi ona bakiyo
    public boolean birinciTarafKazandiMi() {
        return skor1 > skor2;
    }

    // Mac dosyaya yazilirken skorlari tek parca metin haline getiriyo
    String dosyaFormati() {
        if (aciklama == null || aciklama.isEmpty()) {
            return skor1 + "-" + skor2;
        }
        return skor1 + "-" + skor2 + "@" + aciklama;
    }

    // ekranda okunakli gorunsun diye toString i ezdik
    @Override
    public String toString() {
        String ek = (aciklama == null || aciklama.isEmpty()) ? "" : " (" + aciklama + ")";
        return "Oyun " + oyunNo + ": " + skor1 + " - " + skor2 + ek;
    }
}
