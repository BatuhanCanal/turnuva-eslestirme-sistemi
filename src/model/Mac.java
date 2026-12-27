package model;

import exception.GecersizDegerException;
import exception.GecersizSkorException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// iki katilimci arasindaki tek bi mac serisini temsil ediyor
// taraf2 null gelirse bu mac bay gecilen mac demek
public class Mac implements Kaydedilebilir {

    private static int macSayaci = 0; // yeni mac acildikca otomatik artan sayac

    private final int macNo;          // degismemesi icin final yaptik setter i yok
    private final int turnuvaNo;      // hangi turnuvaya ait oldugu da degismiyor
    private Katilimci taraf1;
    private Katilimci taraf2;         // null ise bay maci oluyor
    private MacFormati format;
    private List<OyunSonucu> oyunlar;
    private LocalDate macGunu;
    private MacDurumu durum;
    private int turNo;

    // yeni mac olustururken kullaniliyor macNo sayactan otomatik geliyor
    public Mac(int turnuvaNo, Katilimci taraf1, Katilimci taraf2,
               MacFormati format, LocalDate macGunu, int turNo) {
        this(++macSayaci, turnuvaNo, taraf1, taraf2, format, macGunu, MacDurumu.PLANLANDI, turNo);
    }

    // dosyadan yuklerken eski macNo ve durumu korumak icin bu yapiciyi kullaniyoz
    public Mac(int macNo, int turnuvaNo, Katilimci taraf1, Katilimci taraf2,
               MacFormati format, LocalDate macGunu, MacDurumu durum, int turNo) {
        if (taraf1 == null) {
            throw new GecersizDegerException("1. taraf boş olamaz.");
        }
        if (format == null) {
            throw new GecersizDegerException("Maç formatı boş olamaz.");
        }
        if (turNo < 1) {
            throw new GecersizDegerException("Tur numarası 1'den küçük olamaz.");
        }
        this.macNo = macNo;
        this.turnuvaNo = turnuvaNo;
        this.taraf1 = taraf1;
        this.taraf2 = taraf2;
        this.format = format;
        this.oyunlar = new ArrayList<>();
        setMacGunu(macGunu);
        this.turNo = turNo;
        if (taraf2 == null) {
            this.durum = MacDurumu.OYNANDI; // bay maci acildigi an bitmis sayiliyor
        } else {
            this.durum = (durum == null) ? MacDurumu.PLANLANDI : durum;
        }
    }

    // hazir OyunSonucu nesnesiyle seriye yeni oyun ekliyor
    public void sonucGir(OyunSonucu sonuc) {
        if (sonuc == null) {
            throw new GecersizDegerException("Oyun sonucu boş olamaz.");
        }
        if (taraf2 == null) {
            throw new GecersizSkorException("BAY maçına skor girilemez.");
        }
        if (seriBittiMi()) {
            throw new GecersizSkorException("Seri bittiği için yeni oyun eklenemez.");
        }
        oyunlar.add(sonuc);
        this.durum = MacDurumu.OYNANIYOR;
    }

    // sadece iki skor vererek hizlica oyun eklemek icin overload yaptik
    public void sonucGir(long skor1, long skor2) {
        sonucGir(new OyunSonucu(oyunlar.size() + 1, skor1, skor2));
    }

    // 1. tarafin seride su ana kadar kac oyun aldigini sayiyo
    public int taraf1GalibiyetSayisi() {
        int sayac = 0;
        for (OyunSonucu o : oyunlar) {
            if (o.birinciTarafKazandiMi()) {
                sayac++;
            }
        }
        return sayac;
    }

    // 2. tarafin seride su ana kadar kac oyun aldigini sayiyo
    public int taraf2GalibiyetSayisi() {
        int sayac = 0;
        for (OyunSonucu o : oyunlar) {
            if (!o.birinciTarafKazandiMi()) {
                sayac++;
            }
        }
        return sayac;
    }

    // taraflardan biri gerekli galibiyete ulastiysa seri bitmis oluyo
    public boolean seriBittiMi() {
        if (taraf2 == null || durum == MacDurumu.HUKMEN) {
            return true;
        }
        int gerekli = format.getGerekliGalibiyet();
        return taraf1GalibiyetSayisi() >= gerekli || taraf2GalibiyetSayisi() >= gerekli;
    }

    // seri bittiyse kazanani donuyor bitmediyse null veriyor
    public Katilimci kazananGetir() {
        if (taraf2 == null) {
            return taraf1;
        }
        if (!seriBittiMi()) {
            return null;
        }
        return taraf1GalibiyetSayisi() > taraf2GalibiyetSayisi() ? taraf1 : taraf2;
    }

    // gelmeyen tarafa karsi hukmen galibiyet yaziyor burda elo guncellenmiyor
    public void hukmenVer(Katilimci kazanan) {
        if (taraf2 == null) {
            throw new GecersizDegerException("BAY maçına hükmen verilemez.");
        }
        if (kazanan == null || (!kazanan.equals(taraf1) && !kazanan.equals(taraf2))) {
            throw new GecersizDegerException("Kazanan bu maçın taraflarından biri olmalıdır.");
        }
        oyunlar.clear();
        boolean birinciKazandi = kazanan.equals(taraf1);
        for (int i = 1; i <= format.getGerekliGalibiyet(); i++) {
            oyunlar.add(new OyunSonucu(i, birinciKazandi ? 1 : 0, birinciKazandi ? 0 : 1, "Hukmen"));
        }
        this.durum = MacDurumu.HUKMEN;
    }

    // paket ici erisim biraktik ki disardan menuler macin durumunu kafasina gore degistiremesin
    // sadece model paketindeki Turnuva sonucuIsle icinde cagiriyor
    void durumAyarla(MacDurumu durum) {
        this.durum = durum;
    }

    // dosyadan yukleme bitince yeni mac numaralari eskilerle cakismasin diye sayaci ileri cekiyor
    public static void sayaciGuncelle(int enBuyukMacNo) {
        if (enBuyukMacNo > macSayaci) {
            macSayaci = enBuyukMacNo;
        }
    }

    // veriler.txt deki MAC satirini okuyup Mac nesnesine ceviriyor
    // t2No 0 degilse ama haritada yoksa sessizce bay yapmak yerine hata firlatiyo
    public static Mac satirdanOlustur(String[] alanlar, Map<Integer, Katilimci> katilimciHaritasi) {
        int macNo = Integer.parseInt(alanlar[1].trim());
        int turnuvaNo = Integer.parseInt(alanlar[2].trim());
        int t1No = Integer.parseInt(alanlar[3].trim());
        int t2No = Integer.parseInt(alanlar[4].trim());

        Katilimci t1 = katilimciHaritasi.get(t1No);
        if (t1 == null) {
            throw new GecersizDegerException("1. taraf bulunamadı (kayıt no: " + t1No + ").");
        }
        Katilimci t2 = null;
        if (t2No != 0) {
            t2 = katilimciHaritasi.get(t2No);
            if (t2 == null) {
                throw new GecersizDegerException("2. taraf bulunamadı (kayıt no: " + t2No + ").");
            }
        }

        // turkce locale de buyuk kucuk harf patlamasin diye Locale.ROOT kullandik
        MacFormati format = MacFormati.valueOf(alanlar[5].trim().toUpperCase(Locale.ROOT));
        LocalDate gun = LocalDate.parse(alanlar[6].trim());
        MacDurumu durum = MacDurumu.valueOf(alanlar[7].trim().toUpperCase(Locale.ROOT));
        int turNo = Integer.parseInt(alanlar[8].trim());

        Mac mac = new Mac(macNo, turnuvaNo, t1, t2, format, gun, durum, turNo);
        if (alanlar.length > 9 && !alanlar[9].trim().isEmpty()) {
            String[] parcalar = alanlar[9].trim().split(",");
            int oyunNo = 1;
            for (String parca : parcalar) {
                String temiz = parca.trim();
                if (temiz.isEmpty()) {
                    continue;
                }
                String skorKismi = temiz;
                String aciklama = "";
                int atIndeks = temiz.indexOf("@");
                if (atIndeks != -1) {
                    skorKismi = temiz.substring(0, atIndeks);
                    aciklama = temiz.substring(atIndeks + 1);
                }
                String[] skorlar = skorKismi.split("-");
                long s1 = Long.parseLong(skorlar[0].trim());
                long s2 = Long.parseLong(skorlar[1].trim());
                mac.oyunlar.add(new OyunSonucu(oyunNo++, s1, s2, aciklama));
            }
        }
        return mac;
    }

    // maci dosyaya yazilacak tek satira ceviriyo
    @Override
    public String dosyaSatirinaDonustur() {
        int t2No = (taraf2 == null) ? 0 : taraf2.getKayitNo();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < oyunlar.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(oyunlar.get(i).dosyaFormati());
        }
        return "MAC;" + macNo + ";" + turnuvaNo + ";" + taraf1.getKayitNo() + ";" + t2No
                + ";" + format.name() + ";" + macGunu + ";" + durum.name() + ";" + turNo + ";" + sb;
    }

    // dosyadaki satir etiketini donuyo
    @Override
    public String kayitTuru() {
        return "MAC";
    }

    // zorunlu alanlar doluysa dosyaya yazilabilir diyor
    @Override
    public boolean kaydaHazirMi() {
        return taraf1 != null && format != null && macGunu != null && durum != null;
    }

    // mac numarasini veriyor
    public int getMacNo() {
        return macNo;
    }

    // bagli oldugu turnuva numarasini veriyor
    public int getTurnuvaNo() {
        return turnuvaNo;
    }

    // 1. tarafi veriyor
    public Katilimci getTaraf1() {
        return taraf1;
    }

    // 2. tarafi veriyor bay ise null doner
    public Katilimci getTaraf2() {
        return taraf2;
    }

    // mac formatini veriyor
    public MacFormati getFormat() {
        return format;
    }

    // oynanan oyun sonuclarinin listesini veriyor
    public List<OyunSonucu> getOyunlar() {
        return oyunlar;
    }

    // mac gununu veriyo
    public LocalDate getMacGunu() {
        return macGunu;
    }

    // mac gunu null gelirse direkt hata firlatiyo
    public void setMacGunu(LocalDate macGunu) {
        if (macGunu == null) {
            throw new GecersizDegerException("Maç günü boş olamaz.");
        }
        this.macGunu = macGunu;
    }

    // macin guncel durumunu veriyo
    public MacDurumu getDurum() {
        return durum;
    }

    // macin kacinci turda oldugunu veriyor
    public int getTurNo() {
        return turNo;
    }

    // maci ozet seklinde yazdirmak icin toString i ezdik
    @Override
    public String toString() {
        String ad1 = (taraf1 == null) ? "?" : taraf1.getAd();
        String ad2 = (taraf2 == null) ? "BAY" : taraf2.getAd();
        return "Maç #" + macNo + " (Tur " + turNo + "): " + ad1 + " vs " + ad2 + " [" + durum + "]";
    }
}
