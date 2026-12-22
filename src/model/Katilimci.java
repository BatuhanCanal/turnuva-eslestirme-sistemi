package model;

import exception.GecersizDegerException;
import java.util.Locale;
import java.util.Objects;

public abstract class Katilimci
    implements Puanlanabilir, Kaydedilebilir, Comparable<Katilimci>
{

    public static final double VARSAYILAN_ELO = 1000.0;
    public static final double EN_DUSUK_ELO = 0;
    public static final double EN_YUKSEK_ELO = 4000.0;
    public static final int GALIBIYET_PUANI = 3;
    public static final int AD_EN_FAZLA_UZUNLUK = 40;
    public static final int ORTAK_ALAN_SAYISI = 11;

    private static int sonrakiKayitNo = 1;

    private final int kayitNo;
    private final int turnuvaNo;
    private String ad;
    private double elo;
    private int galibiyet;
    private int maglubiyet;
    private long atilanSkor;
    private long yenilenSkor;
    private boolean checkInYapti;

    protected Katilimci(int turnuvaNo, String ad, double elo) {
        this(sonrakiKayitNo, turnuvaNo, ad, elo);
        sonrakiKayitNo++;
    }

    protected Katilimci(int kayitNo, int turnuvaNo, String ad, double elo) {
        if (kayitNo < 1) {
            throw new GecersizDegerException(
                "Kayıt numarası 1'den küçük olamaz: " + kayitNo
            );
        }
        if (turnuvaNo < 1) {
            throw new GecersizDegerException(
                "Turnuva numarası 1'den küçük olamaz: " + turnuvaNo
            );
        }
        this.kayitNo = kayitNo;
        this.turnuvaNo = turnuvaNo;
        setAd(ad);
        setElo(elo);
    }

    // Alt sınıflar için metotlar tanımlanıyor.
    // Tekrar kaydı önleyen anahtar.
    public abstract String benzersizAnahtar();

    // Bu katılımcı verilen oyunun turnuvasına katılabilir mi?
    public abstract boolean oyunaUygunMu(Oyun oyun);

    // Ekranda gösterilecek tür: Oyuncu ya da Takım gibi.
    public abstract String katilimciTuru();

    // Bir serinin sonucunu istatistiklere ekleyen metot eziliyor.
    @Override
    public void sonucEkle(long atilan, long yenilen, boolean kazandi) {
        if (atilan < 0 || yenilen < 0) {
            throw new GecersizDegerException("Skor toplamı negatif olamaz.");
        }
        atilanSkor += atilan;
        yenilenSkor += yenilen;
        if (kazandi) {
            galibiyet++;
        } else {
            maglubiyet++;
        }
    }

    // Galiyet başına kaç puan verildiyse onunla çarpılıyor.
    @Override
    public int puanHesapla() {
        return galibiyet * GALIBIYET_PUANI;
    }

    @Override
    public long averajGetir() {
        return atilanSkor - yenilenSkor;
    }

    // Oynanan toplam seri sayısı tanımlanıyor.
    public int oynananMacSayisi() {
        return galibiyet + maglubiyet;
    }

    // Kazanma oranını tanımlayan metot. 0 ile 1 arasında bir değer alır hiç yok ise 0 değerini alır.
    public float kazanmaOrani() {
        int toplam = oynananMacSayisi();
        return toplam == 0 ? 0f : (float) galibiyet / toplam;
    }

    // Oyuncu ve Takım satırlarının ortak kısmı
    // kayıtNo;turnuvaNo;ad;anahtar;ELO;galibiyet;mağlubiyet;atılan;yenilen;check-in
    protected String ortakAlanlarSatiri() {
        return (
            kayitNo +
            ";" +
            turnuvaNo +
            ";" +
            ad +
            ";" +
            benzersizAnahtar() +
            ";" +
            elo +
            ";" +
            galibiyet +
            ";" +
            maglubiyet +
            ";" +
            atilanSkor +
            ";" +
            yenilenSkor +
            ";" +
            checkInYapti
        );
    }

    // Dosyadan okunan satırdaki istatistik alanlarını yani 6-10. alanları yükler.
    protected final void istatistikleriYukle(String[] alanlar) {
        setGalibiyet(Integer.parseInt(alanlar[6].trim()));
        setMaglubiyet(Integer.parseInt(alanlar[7].trim()));
        setAtilanSkor(Long.parseLong(alanlar[8].trim()));
        setYenilenSkor(Long.parseLong(alanlar[9].trim()));
        setCheckInYapti(Boolean.parseBoolean(alanlar[10].trim()));
    }

    // Ad ve anahatar dolu ise dosyaya yazılabilir.
    @Override
    public boolean kaydaHazirMi() {
        String anahtar = benzersizAnahtar();
        return (
            ad != null && !ad.isEmpty() && anahtar != null && !anahtar.isEmpty()
        );
    }

    // Şimdiye kadar verilmiş en büyük kayıt numarasını getiren metot.
    public static int getToplamKayitSayisi() {
        return sonrakiKayitNo - 1;
    }

    // Dosyadan yükleme bittikten sonra çağırılır.
    // Yeni kayıtların numarası yüklenenler ile çakışmasın diye en büyük numaranın bir fazlasını çeker.
    public static void sayaciGuncelle(int enBuyukKayitNo) {
        if (enBuyukKayitNo >= sonrakiKayitNo) {
            sonrakiKayitNo = enBuyukKayitNo + 1;
        }
    }

    // Anahtarın büyük küçük harften bağımsız halini oluşturan metot tanımlanıyor.
    private String kucukAnahtar() {
        String anahtar = benzersizAnahtar();
        return anahtar == null ? "" : anahtar.toLowerCase(Locale.ROOT);
    }

    // Aynı sınıfta aynı turnuvada ve aynı anahtara sahip olan nesneler birbirine eşittir.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Katilimci diger = (Katilimci) o;
        return (
            turnuvaNo == diger.turnuvaNo &&
            kucukAnahtar().equals(diger.kucukAnahtar())
        );
    }

    // equals ile aynı alanları kullanır.
    @Override
    public int hashCode() {
        return Objects.hash(getClass().getName(), turnuvaNo, kucukAnahtar());
    }

    // Elo yüksekten düşüğe eğer eşitse de kayıt numarası küçükten büyüğe sıralar.
    @Override
    public int compareTo(Katilimci diger) {
        int sonuc = Double.compare(diger.elo, this.elo);
        if (sonuc != 0) {
            return sonuc;
        }
        return Integer.compare(this.kayitNo, diger.kayitNo);
    }

    // toString metodunu ezerek istediğimiz çıktı şeklini veriyoruz.
    //Örnek olarak "#3 Batuhan [Oyuncu] ELO 1200 | 2G 1M | 6 puan".
    @Override
    public String toString() {
        return (
            "#" +
            kayitNo +
            " " +
            ad +
            " [" +
            katilimciTuru() +
            "] ELO " +
            (int) Math.round(elo) +
            " | " +
            galibiyet +
            "G " +
            maglubiyet +
            "M | " +
            puanHesapla() +
            " puan"
        );
    }

    // Setter Getter metotları tanımlanıyor.
    public int getKayitNo() {
        return kayitNo;
    }

    public int getTurnuvaNo() {
        return turnuvaNo;
    }

    public String getAd() {
        return ad;
    }

    public final void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException("Ad boş olamaz.");
        }
        if (ad.contains(";") || ad.contains(",")) {
            throw new GecersizDegerException(
                "Ad ; ve , karakteri içeremez: " + ad
            );
        }
        if (ad.trim().length() > AD_EN_FAZLA_UZUNLUK) {
            throw new GecersizDegerException(
                "Ad en fazla " +
                    AD_EN_FAZLA_UZUNLUK +
                    " karakter olabilir. Adınızın uzunluğu: " +
                    ad.trim().length()
            );
        }
        this.ad = ad.trim();
    }

    public double getElo() {
        return elo;
    }

    public final void setElo(double elo) {
        if (elo < EN_DUSUK_ELO || elo > EN_YUKSEK_ELO) {
            throw new GecersizDegerException(
                "Elo " +
                    EN_DUSUK_ELO +
                    "-" +
                    EN_YUKSEK_ELO +
                    " arasında olmalıdır: " +
                    elo
            );
        }
        this.elo = elo;
    }

    public int getGalibiyet() {
        return galibiyet;
    }

    public void setGalibiyet(int galibiyet) {
        this.galibiyet = negatifOlamaz(galibiyet, "Galibiyet");
    }

    public int getMaglubiyet() {
        return maglubiyet;
    }

    public void setMaglubiyet(int maglubiyet) {
        this.maglubiyet = negatifOlamaz(maglubiyet, "Mağlubiyet");
    }

    public long getAtilanSkor() {
        return atilanSkor;
    }

    public void setAtilanSkor(long atilanSkor) {
        if (atilanSkor < 0) {
            throw new GecersizDegerException(
                "Atılan Skor negatif olamaz: " + atilanSkor
            );
        }
        this.atilanSkor = atilanSkor;
    }

    public long getYenilenSkor() {
        return yenilenSkor;
    }

    public void setYenilenSkor(long yenilenSkor) {
        if (yenilenSkor < 0) {
            throw new GecersizDegerException(
                "Yenilen Skor negatif olamaz: " + yenilenSkor
            );
        }
        this.yenilenSkor = yenilenSkor;
    }

    public boolean isCheckInYapti() {
        return checkInYapti;
    }

    public void setCheckInYapti(boolean checkInYapti) {
        this.checkInYapti = checkInYapti;
    }

    // int sayaçlar için ortak bir negatif kontrolü
    private static int negatifOlamaz(int deger, String alanAdi) {
        if (deger < 0) {
            throw new GecersizDegerException(
                alanAdi + " negatif olamaz: " + deger
            );
        }
        return deger;
    }
}
