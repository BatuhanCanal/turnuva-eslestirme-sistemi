package model;

import exception.GecersizDegerException;
import exception.KadroGecersizException;
import exception.KayitKapaliException;
import util.EloHesaplayici;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

// lig cift devreli lig ve eleme turnuvalarinin ortak ata sinifi
// ortak alanlar ve degismemesi gereken sonuc isleme kurallari burda duruyor
public abstract class Turnuva implements Eslestirilebilir, Kaydedilebilir {

    private static int sonrakiTurnuvaNo = 1; // yeni turnuvalara sirayla numara veriyor

    private final int turnuvaNo;             // kimlik gibi oldugu icin final yaptik setter yok
    private String ad;
    private Oyun oyun;
    private MacFormati format;
    private LocalDate baslangicTarihi;
    private LocalDate kayitSonTarihi;
    private int turArasiGun;
    private List<Katilimci> katilimcilar;
    private TreeMap<Integer, List<Mac>> turlar;

    // simulasyondaki thread ler ayni anda buraya yazdigi icin bunlar ortak veri
    // synchronized olmazsa oynananMacSayisi kaybolabiliyor ya da ArrayList patlayabiliyor
    private final List<Mac> tamamlananMaclar = new ArrayList<>();
    private int oynananMacSayisi;

    // yeni turnuva acarken alt siniflar bunu cagiriyor
    protected Turnuva(String ad, Oyun oyun, MacFormati format,
                      LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        this(sonrakiTurnuvaNo++, ad, oyun, format, baslangicTarihi, kayitSonTarihi, turArasiGun);
    }

    // dosyadan yuklerken eski turnuvaNo korunuyor
    protected Turnuva(int turnuvaNo, String ad, Oyun oyun, MacFormati format,
                      LocalDate baslangicTarihi, LocalDate kayitSonTarihi, int turArasiGun) {
        if (turnuvaNo < 1) {
            throw new GecersizDegerException("Turnuva numarası 1'den küçük olamaz.");
        }
        if (oyun == null || format == null) {
            throw new GecersizDegerException("Oyun ve maç formatı boş olamaz.");
        }
        if (baslangicTarihi == null || kayitSonTarihi == null) {
            throw new GecersizDegerException("Tarihler boş olamaz.");
        }
        if (turArasiGun < 0) {
            throw new GecersizDegerException("Tur arası gün negatif olamaz.");
        }
        this.turnuvaNo = turnuvaNo;
        setAd(ad);
        this.oyun = oyun;
        this.format = format;
        this.baslangicTarihi = baslangicTarihi;
        this.kayitSonTarihi = kayitSonTarihi;
        this.turArasiGun = turArasiGun;
        this.katilimcilar = new ArrayList<>();
        this.turlar = new TreeMap<>();
        this.oynananMacSayisi = 0;
    }

    // turnuva formatinin ekranda gorunecek adini alt siniflar donuyo
    public abstract String formatAdi();

    // turnuvanin bitip bitmedigini her format kendi kuralina gore kontrol ediyo
    public abstract boolean bittiMi();

    // turnuva bittiyse sampiyonu donuyo bitmediyse null veriyor
    public abstract Katilimci sampiyon();

    // turnuvaya yeni katilimci ekliyor sure gectiyse ya da kadro uymuyosa checked exception atiyor
    public void katilimciEkle(Katilimci k) throws KayitKapaliException, KadroGecersizException {
        if (k == null) {
            throw new GecersizDegerException("Katılımcı boş olamaz.");
        }
        if (LocalDate.now().isAfter(kayitSonTarihi) || !turlar.isEmpty()) {
            throw new KayitKapaliException("Kayıtlar kapandı. Son tarih: " + kayitSonTarihi);
        }
        if (!k.oyunaUygunMu(this.oyun)) {
            throw new KadroGecersizException(k.getAd() + " bu oyun için uygun değil: " + oyun);
        }
        katilimcilar.add(k);
    }

    // sadece check-in yapanlari ayiklayip donuyor yapmayanlari continue ile atliyoz
    public List<Katilimci> checkInYapanlar() {
        List<Katilimci> hazirlar = new ArrayList<>();
        for (Katilimci k : katilimcilar) {
            if (!k.isCheckInYapti()) {
                continue;
            }
            hazirlar.add(k);
        }
        return hazirlar;
    }

    // alt siniflar yeni mac uretirken bunu kullaniyor disardan rastgele mac acilmasin diye protected
    protected Mac yeniMacOlustur(Katilimci a, Katilimci b, int turNo) {
        LocalDate macGunu = baslangicTarihi.plusDays((long) (turNo - 1) * turArasiGun);
        Mac mac = new Mac(turnuvaNo, a, b, format, macGunu, turNo);
        if (!turlar.containsKey(turNo)) {
            turlar.put(turNo, new ArrayList<>());
        }
        turlar.get(turNo).add(mac);
        return mac;
    }

    // dosyadan yuklerken maci hem tura ekliyor hem de mac bitmisse sayaci ve listeyi guncelliyor
    // bunu yapmazsak program acilinca oynananMacSayisi sifir kaliyo simulasyonda sayilar tutmuyo
    public synchronized void kayittanMacEkle(Mac mac) {
        if (mac == null) {
            throw new GecersizDegerException("Maç boş olamaz.");
        }
        int turNo = mac.getTurNo();
        if (!turlar.containsKey(turNo)) {
            turlar.put(turNo, new ArrayList<>());
        }
        turlar.get(turNo).add(mac);
        if ((mac.getDurum() == MacDurumu.OYNANDI || mac.getDurum() == MacDurumu.HUKMEN)
                && !tamamlananMaclar.contains(mac)) {
            tamamlananMaclar.add(mac);
            oynananMacSayisi++;
        }
    }

    // biten bi macin puan istatistik ve elo guncellemesi sadece burdan geciyo
    // alt siniflar kurali bozmasin diye final yaptik
    // simulasyondaki thread ler ayni anda girmesin diye de synchronized koyduk
    public final synchronized void sonucuIsle(Mac mac) {
        if (mac == null || tamamlananMaclar.contains(mac) || !mac.seriBittiMi()) {
            return;
        }
        if (mac.getDurum() != MacDurumu.HUKMEN) {
            mac.durumAyarla(MacDurumu.OYNANDI);
        }
        if (mac.getTaraf2() != null) {
            long toplam1 = 0;
            long toplam2 = 0;
            for (OyunSonucu o : mac.getOyunlar()) {
                toplam1 += o.getSkor1();
                toplam2 += o.getSkor2();
            }
            Katilimci kazanan = mac.kazananGetir();
            boolean birinciKazandi = mac.getTaraf1().equals(kazanan);
            mac.getTaraf1().sonucEkle(toplam1, toplam2, birinciKazandi);
            mac.getTaraf2().sonucEkle(toplam2, toplam1, !birinciKazandi);
            // hukmen degilse iki tarafin elo sunu da guncelliyoz
            if (mac.getDurum() != MacDurumu.HUKMEN) {
                EloHesaplayici.guncelle(mac.getTaraf1(), mac.getTaraf2(), birinciKazandi);
            }
        }
        tamamlananMaclar.add(mac);
        oynananMacSayisi++;
    }

    // dosyaya yazilirken hangi alt sinif oldugunu belirtmek icin alt siniflar bunu eziyor
    protected String turKodu() {
        return "GENEL";
    }

    // dosyadan yukleme bitince yeni turnuva numaralari cakismasin diye sayaci ileri aliyor
    public static void sayaciGuncelle(int enBuyukTurnuvaNo) {
        if (enBuyukTurnuvaNo >= sonrakiTurnuvaNo) {
            sonrakiTurnuvaNo = enBuyukTurnuvaNo + 1;
        }
    }

    // veriler.txt deki TURNUVA satirindan ilgili alt sinif nesnesini uretiyor
    public static Turnuva satirdanOlustur(String[] alanlar) {
        int no = Integer.parseInt(alanlar[1].trim());
        String ad = alanlar[2].trim();
        Oyun oyun = Oyun.valueOf(alanlar[3].trim().toUpperCase(Locale.ROOT));
        String tur = alanlar[4].trim().toUpperCase(Locale.ROOT);
        MacFormati format = MacFormati.valueOf(alanlar[5].trim().toUpperCase(Locale.ROOT));
        LocalDate baslangic = LocalDate.parse(alanlar[6].trim());
        LocalDate kayitSon = LocalDate.parse(alanlar[7].trim());
        int turArasiGun = Integer.parseInt(alanlar[8].trim());

        switch (tur) {
            case "LIG":
                return new LigTurnuvasi(no, ad, oyun, format, baslangic, kayitSon, turArasiGun);
            case "CIFT_LIG":
                return new CiftDevreliLigTurnuvasi(no, ad, oyun, format, baslangic, kayitSon, turArasiGun);
            case "ELEME":
                return new EleminasyonTurnuvasi(no, ad, oyun, format, baslangic, kayitSon, turArasiGun);
            default:
                throw new GecersizDegerException("Bilinmeyen turnuva türü: " + tur);
        }
    }

    // turnuvayi veriler.txt formatina ceviriyor
    @Override
    public String dosyaSatirinaDonustur() {
        return "TURNUVA;" + turnuvaNo + ";" + ad + ";" + oyun.name() + ";" + turKodu()
                + ";" + format.name() + ";" + baslangicTarihi + ";" + kayitSonTarihi + ";" + turArasiGun;
    }

    // dosyadaki kayit etiketini donuyor
    @Override
    public String kayitTuru() {
        return "TURNUVA";
    }

    // temel alanlar doluysa dosyaya yazilabilir diyor
    @Override
    public boolean kaydaHazirMi() {
        return ad != null && !ad.isEmpty() && oyun != null && format != null
                && baslangicTarihi != null && kayitSonTarihi != null;
    }

    // turnuva numarasini veriyor
    public int getTurnuvaNo() {
        return turnuvaNo;
    }

    // turnuva adini veriyo
    public String getAd() {
        return ad;
    }

    // bos ya da noktalivirgul iceren turnuva adina izin vermiyo
    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException("Turnuva adı boş olamaz.");
        }
        if (ad.contains(";")) {
            throw new GecersizDegerException("Turnuva adı ';' içeremez.");
        }
        this.ad = ad.trim();
    }

    // siradaki turnuva numarasini veriyo
    public static int getSonrakiTurnuvaNo() {
        return sonrakiTurnuvaNo;
    }

    // turnuvanin oyununu veriyor
    public Oyun getOyun() {
        return oyun;
    }

    // mac formatini veriyor
    public MacFormati getFormat() {
        return format;
    }

    // baslangic tarihini veriyor
    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }

    // kayit son tarihini veriyor
    public LocalDate getKayitSonTarihi() {
        return kayitSonTarihi;
    }

    // turlar arasindaki gun sayisini veriyor
    public int getTurArasiGun() {
        return turArasiGun;
    }

    // turnuvaya kayitli katilimcilarin listesini veriyor
    public List<Katilimci> getKatilimcilar() {
        return katilimcilar;
    }

    // tur numarasina gore sirali mac haritasini veriyor
    public TreeMap<Integer, List<Mac>> getTurlar() {
        return turlar;
    }

    // tamamlanmis maclarin listesini veriyo
    public List<Mac> getTamamlananMaclar() {
        return tamamlananMaclar;
    }

    // oynanan toplam mac sayisini veriyo
    public int getOynananMacSayisi() {
        return oynananMacSayisi;
    }

    // turnuvayi listede duzgun gostermek icin toString i ezdik
    @Override
    public String toString() {
        return "#" + turnuvaNo + " " + ad + " (" + oyun + " - " + formatAdi() + ", " + format + ")";
    }
}
